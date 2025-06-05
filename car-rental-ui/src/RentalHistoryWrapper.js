// RentalHistoryWrapper.js
import { useLocation } from 'react-router-dom';
import RentalHistory from './RentalHistory';

export default function RentalHistoryWrapper() {
  const location = useLocation();
  const customerId = location.state?.customerId;

  return <RentalHistory customerId={customerId} />;
}