import React, { useEffect, useState } from 'react';
import axios from 'axios';

export default function AdminCarManager() {
  const [cars, setCars] = useState([]);
  const [form, setForm] = useState({
    model: '',
    pricePerDay: '',
    location: '',
    imageName: ''
  });
  const [editingId, setEditingId] = useState(null);

  useEffect(() => {
    fetchCars();
  }, []);

  const fetchCars = async () => {
    try {
      const res = await axios.get('http://localhost:8080/admin/cars');
      setCars(res.data);
    } catch (err) {
      console.error('Error fetching cars:', err);
    }
  };

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await axios.put(`http://localhost:8080/admin/cars/${editingId}`, form);
      } else {
        await axios.post('http://localhost:8080/admin/cars', form);
      }
      setForm({ model: '', pricePerDay: '', location: '', imageName: '' });
      setEditingId(null);
      fetchCars();
    } catch (err) {
      console.error('Error saving car:', err);
    }
  };

  const handleEdit = (car) => {
    setForm(car);
    setEditingId(car._id);
  };

  const handleDelete = async (id) => {
    try {
      await axios.delete(`http://localhost:8080/admin/cars/${id}`);
      fetchCars();
    } catch (err) {
      console.error('Error deleting car:', err);
    }
  };

  return (
    <div>
      <h2>Manage Cars</h2>

      <form onSubmit={handleSubmit}>
        <input type="text" name="model" placeholder="Model" value={form.model} onChange={handleChange} required />
        <input type="number" name="pricePerDay" placeholder="Price per day" value={form.pricePerDay} onChange={handleChange} required />
        <input type="text" name="location" placeholder="Location" value={form.location} onChange={handleChange} required />
        <input type="text" name="imageName" placeholder="Image Name" value={form.imageName} onChange={handleChange} />
        <button type="submit">{editingId ? 'Update' : 'Add'} Car</button>
      </form>

      <table border="1" style={{ marginTop: '20px', width: '100%' }}>
        <thead>
          <tr>
            <th>Model</th>
            <th>Price</th>
            <th>Location</th>
            <th>Image</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {cars.map(car => (
            <tr key={car._id}>
              <td>{car.model}</td>
              <td>${car.pricePerDay}</td>
              <td>{car.location}</td>
              <td>{car.imageName}</td>
              <td>
                <button onClick={() => handleEdit(car)}>Edit</button>
                <button onClick={() => handleDelete(car._id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}