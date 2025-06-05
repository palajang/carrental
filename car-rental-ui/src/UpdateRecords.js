// src/UpdateRecords.js
import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './InsertForm.css';

const defaultFields = {
  cars: ['model', 'pricePerDay', 'location'],
  customers: ['firstName', 'lastName', 'username', 'email','driversLicense', 'phoneNumber'],
  locations: ['city', 'state', 'zip'],
  maintenanceRecords: ['car_model', 'maintenance_date', 'maintenance_type', 'cost'],
  payments: ['rentalId', 'amount', 'paymentMethod', 'paymentDate'],
  rentals: ['car_model', 'customer_name', 'startDate', 'endDate', 'rental_period']
};

export default function UpdateRecords() {
  const { collection } = useParams();
  const navigate = useNavigate();
  const [records, setRecords] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [formData, setFormData] = useState({});

  useEffect(() => {
    axios.get(`http://localhost:8080/admin/${collection}`)
      .then(res => {
        console.log('✅ Loaded records:', res.data);
        setRecords(res.data);
      })
      .catch(err => console.error('❌ Error fetching:', err));
  }, [collection]);

  const extractId = (record) => {
    if (!record || !record._id) return Math.random().toString(36).substring(2, 10);
    if (typeof record._id === 'object') {
      if (record._id.$oid) return record._id.$oid;
      return record._id.timestamp?.toString() || JSON.stringify(record._id);
    }
    return record._id.toString();
  };

  const handleEditClick = (record) => {
    const recordId = extractId(record);
    console.log('✏️ Start editing record with ID:', recordId);
    setEditingId(recordId);
    setFormData(record);
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleUpdate = async () => {
    try {
      const id = editingId?.toString();
      const endpoint = `http://localhost:8080/admin/${collection}/${id}`;
      console.log('📤 Submitting update to:', endpoint);
      console.log('📦 Payload:', formData);

      await axios.put(endpoint, formData);
      alert('✅ Record updated!');
      setEditingId(null);

      const refreshed = await axios.get(`http://localhost:8080/admin/${collection}`);
      setRecords(refreshed.data);
    } catch (err) {
      alert('❌ Update failed');
      console.error(err);
    }
  };

  return (
    <div className="insert-page">
      <h2 className="insert-heading">Update {collection}</h2>
      <div className="insert-card">
        {records.length > 0 ? (
          <table>
            <thead>
              <tr>
                {defaultFields[collection].map(field => (
                  <th key={`header-${field}`}>{field}</th>
                ))}
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {records.map((record) => {
                const recordId = extractId(record);
                const isEditing = editingId === recordId;
                return (
                  <tr key={`row-${recordId}`} className={isEditing ? 'editing-row' : ''}>
                    {defaultFields[collection].map(field => (
                      <td key={`cell-${recordId}-${field}`}>
                        {isEditing ? (
                          <input
                            name={field}
                            value={formData[field] || ''}
                            onChange={handleChange}
                          />
                        ) : (
                          record[field]
                        )}
                      </td>
                    ))}
                    <td>
                      {isEditing ? (
                        <button className="submit-btn" onClick={handleUpdate}>Save</button>
                      ) : (
                        <button className="submit-btn" onClick={() => handleEditClick(record)}>Edit</button>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        ) : <p>No records found.</p>}

        <div className="form-buttons">
          <button className="cancel-btn" onClick={() => navigate('/admin-dashboard')}>Close</button>
        </div>
      </div>
    </div>
  );
}