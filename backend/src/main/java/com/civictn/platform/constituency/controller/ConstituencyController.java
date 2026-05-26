package com.civictn.platform.constituency.controller;

import com.civictn.platform.common.dto.ApiResponse;
import com.civictn.platform.common.dto.PageDto;
import com.civictn.platform.constituency.dto.ConstituencyDto;
import com.civictn.platform.constituency.dto.MlaDto;
import com.civictn.platform.constituency.dto.PincodeLookupResponse;
import com.civictn.platform.constituency.service.ConstituencyService;
import com.civictn.platform.constituency.service.PincodeServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/constituencies")
@RequiredArgsConstructor
public class ConstituencyController {

    private final ConstituencyService constituencyService;
    private final PincodeServiceImpl pincodeService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageDto<ConstituencyDto>>> listAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "250") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "number"));
        Page<ConstituencyDto> result = constituencyService.listAll(pageable);
        PageDto<ConstituencyDto> dto = PageDto.from(result, c -> c);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ConstituencyDto>> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.success(constituencyService.getById(id)));
    }

    @GetMapping("/by-pincode/{pincode}")
    public ResponseEntity<ApiResponse<PincodeLookupResponse>> lookupByPincode(@PathVariable("pincode") String pincode) {
        return ResponseEntity.ok(ApiResponse.success(pincodeService.lookup(pincode)));
    }

    @GetMapping("/{id}/mla")
    public ResponseEntity<ApiResponse<MlaDto>> getCurrentMla(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.success(constituencyService.getCurrentMla(id)));
    }
}
