import { MapContainer, TileLayer, CircleMarker, Popup } from 'react-leaflet';
import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import ConstituencyPopup from './ConstituencyPopup.jsx';
import { TN_CENTER, getCentroidForConstituency } from '../data/constituencyCentroids.js';

export default function TnConstituencyMap() {
  const { t } = useTranslation();
  const { data, loading, error } = useApi('/constituencies');

  if (loading) {
    return (
      <div className="flex h-[60vh] items-center justify-center">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-4">
        <Alert variant="error">{error}</Alert>
      </div>
    );
  }

  const constituencies = Array.isArray(data) ? data : data?.content || [];

  return (
    <div className="h-[70vh] w-full overflow-hidden rounded-lg border border-gray-200">
      <MapContainer
        center={TN_CENTER}
        zoom={7}
        scrollWheelZoom
        className="h-full w-full"
        aria-label={t('map.title')}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {constituencies.map((c) => {
          const number = c.number ?? c.id;
          const center = c.latitude && c.longitude
            ? [c.latitude, c.longitude]
            : getCentroidForConstituency(number);
          return (
            <CircleMarker
              key={c.id ?? number}
              center={center}
              radius={7}
              pathOptions={{ color: '#dc2626', fillColor: '#dc2626', fillOpacity: 0.6, weight: 1 }}
            >
              <Popup>
                <ConstituencyPopup constituency={c} />
              </Popup>
            </CircleMarker>
          );
        })}
      </MapContainer>
    </div>
  );
}
