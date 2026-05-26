package com.civictn.platform.constituency.service;

import com.civictn.platform.common.exception.ApiException;
import com.civictn.platform.constituency.dto.ConstituencyDto;
import com.civictn.platform.constituency.dto.MlaDto;
import com.civictn.platform.constituency.entity.Constituency;
import com.civictn.platform.constituency.entity.Mla;
import com.civictn.platform.constituency.repository.ConstituencyRepository;
import com.civictn.platform.constituency.repository.MlaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstituencyService {

    private final ConstituencyRepository constituencyRepository;
    private final MlaRepository mlaRepository;

    public Page<ConstituencyDto> listAll(Pageable pageable) {
        return constituencyRepository.findAll(pageable).map(ConstituencyDto::from);
    }

    public List<ConstituencyDto> listAllOrdered() {
        return constituencyRepository.findAllByOrderByNumberAsc()
                .stream()
                .map(ConstituencyDto::from)
                .toList();
    }

    public ConstituencyDto getById(Long id) {
        Constituency c = constituencyRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Constituency not found: id=" + id));
        return ConstituencyDto.from(c);
    }

    public ConstituencyDto getByNumber(Integer number) {
        Constituency c = constituencyRepository.findByNumber(number)
                .orElseThrow(() -> ApiException.notFound("Constituency not found: number=" + number));
        return ConstituencyDto.from(c);
    }

    public MlaDto getCurrentMla(Long constituencyId) {
        if (!constituencyRepository.existsById(constituencyId)) {
            throw ApiException.notFound("Constituency not found: id=" + constituencyId);
        }
        Mla mla = mlaRepository.findByConstituency_Id(constituencyId)
                .orElseThrow(() -> ApiException.notFound("No MLA found for constituency id=" + constituencyId));
        return MlaDto.from(mla);
    }
}
