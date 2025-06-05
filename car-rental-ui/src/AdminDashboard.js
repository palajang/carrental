import React from 'react';
import { useNavigate } from 'react-router-dom';
import './AdminDashboard.css';

const collections = [
  'cars',
  'customers',
  'locations',
  'maintenanceRecords',
  'payments',
  'rentals'
];

export default function AdminDashboard() {
  const navigate = useNavigate();

  const handleAction = (collection, action) => {
    if (action === 'view') {
      navigate(`/admin-view/${collection}`);
    } else if (action === 'insert') {
      navigate(`/admin-insert/${collection}`);
    } else if (action === 'update') {
      navigate(`/admin-update/${collection}`);
    } else if (action === 'delete') {
      navigate(`/admin-delete/${collection}`); // Optional: if you build delete route
    }
  };

  return (
    <div className="admin-dashboard">
      <div className="insights-button-container">
        <button onClick={() => navigate('/admin-insights')}>Insights</button>
      </div>
  
      <h2>Admin Dashboard</h2>
  
      <table className="collection-table">
        <thead>
          <tr>
            <th>Collection</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {collections.map((col) => (
            <tr key={col}>
              <td><strong>{col}</strong></td>
              <td>
                <button onClick={() => handleAction(col, 'insert')}>Insert</button>
                <button onClick={() => handleAction(col, 'update')}>Update</button>
                <button onClick={() => handleAction(col, 'view')}>View</button>
                <button onClick={() => handleAction(col, 'delete')}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}