import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './AdminDashboard.css';
import './ViewRecords.css';

const defaultFields = {
  cars: ['model', 'pricePerDay', 'location'],
  customers: ['firstName', 'lastName', 'username', 'email','driversLicense', 'phoneNumber'],
  locations: ['city', 'state', 'zip'],
  maintenanceRecords: ['car_model', 'maintenance_date', 'maintenance_type', 'cost'],
  payments: ['rentalId', 'amount', 'paymentMethod', 'paymentDate'],
  rentals: ['car_model', 'customer_name', 'startDate', 'endDate', 'rental_period']
};

export default function ViewRecords() {
  const { collection } = useParams();
  const navigate = useNavigate();
  const [records, setRecords] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const res = await axios.get(`http://localhost:8080/admin/${collection}`);
        setRecords(res.data);
      } catch (err) {
        console.error('Failed to fetch records:', err);
      }
    };
    fetchData();
  }, [collection]);

  return (
    <div className="insert-page">
      <h2 className="insert-heading">View {collection}</h2>

      <div className="insert-card">
        {records.length > 0 ? (
          <table>
            <thead>
              <tr>
                {defaultFields[collection]?.map((field) => (
                  <th key={field}>{field}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {records.map((item, idx) => (
                <tr key={idx}>
                  {defaultFields[collection]?.map((field) => (
                    <td key={field}>{item[field]}</td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        ) : (
          <p>No records found.</p>
        )}
        <div className="form-buttons">
          <button className="cancel-btn" onClick={() => navigate('/admin-dashboard')}>
            Close
          </button>
        </div>
      </div>
    </div>
  );
}