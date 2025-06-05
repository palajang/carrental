import React, { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './PaymentPage.css';

export default function PaymentPage() {
  const location = useLocation();
  const navigate = useNavigate();

  const { car, startDate, endDate, customerId } = location.state || {};

  const [paymentMethod, setPaymentMethod] = useState('Card');
  const [processing, setProcessing] = useState(false);

  if (!car || !startDate || !endDate || !customerId) {
    return <div>No booking details found. Please go back to Dashboard.</div>;
  }

  const calculateDays = (start, end) => {
    const startD = new Date(start);
    const endD = new Date(end);
    const timeDiff = endD.getTime() - startD.getTime();
    const days = Math.ceil(timeDiff / (1000 * 3600 * 24)) + 1;
    return days;
  };

  const totalDays = calculateDays(startDate, endDate);
  const totalAmount = car.pricePerDay * totalDays;

  const handlePayment = async () => {
    setProcessing(true);
    try {
      // Step 1: Create rental with customerId
      const rentalRes = await axios.post('http://localhost:8080/rentals', {
        carId: car._id || car.id,
        customerId: customerId,  // ✨ attach customer ID here
        startDate: startDate,
        endDate: endDate
      });

      const rentalId = rentalRes.data.id;
      console.log('Rental created with ID:', rentalId);

      // Step 2: Create payment linked to rental
      await axios.post('http://localhost:8080/payments', {
        rentalId: rentalId,
        amount: totalAmount,
        paymentMethod: paymentMethod,
      });

      alert('🎉 Payment Successful! Booking Confirmed!');
      navigate('/'); // Redirect back to Dashboard
    } catch (err) {
      console.error('Payment error:', err);
      alert('Payment Failed. Please try again.');
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div className="payment-page">
      <h2>Payment for {car.model}</h2>
      <p><b>Rental Dates:</b> {startDate} to {endDate}</p>
      <p><b>Total Days:</b> {totalDays}</p>
      <p><b>Price per Day:</b> ${car.pricePerDay}</p>
      <h3>Total Amount: ${totalAmount}</h3>

      <div className="payment-methods">
        <label>
          <input type="radio" value="Card" checked={paymentMethod === 'Card'} onChange={(e) => setPaymentMethod(e.target.value)} />
          Card
        </label>
        <label>
          <input type="radio" value="PayPal" checked={paymentMethod === 'PayPal'} onChange={(e) => setPaymentMethod(e.target.value)} />
          PayPal
        </label>
        <label>
          <input type="radio" value="NetBanking" checked={paymentMethod === 'NetBanking'} onChange={(e) => setPaymentMethod(e.target.value)} />
          NetBanking
        </label>
      </div>

      <button className="pay-button" onClick={handlePayment} disabled={processing}>
        {processing ? 'Processing...' : 'Pay Now'}
      </button>
    </div>
  );
}
