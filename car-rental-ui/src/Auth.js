import './App.css';
import Dashboard from './Dashboard';
import { useState } from 'react';
import axios from 'axios';

function App() {
  const [mode, setMode] = useState('login'); // 'login' or 'register'
  const [form, setForm] = useState({
    firstName: '', lastName: '', username: '', email: '',
    password: '', confirmPassword: '', driversLicense: '', phoneNumber: ''
  });
  const [message, setMessage] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);

  const changeHandler = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const submitForm = async () => {
    try {
      if (mode === 'register') {
        if (form.password !== form.confirmPassword) {
          setMessage("Passwords do not match.");
          return;
        }

        const res = await axios.post("http://localhost:8080/auth/register", form);
        setMessage(res.data);
      } else {
        const res = await axios.post(`http://localhost:8080/auth/login`, null, {
          params: {
            loginId: form.email || form.username,
            password: form.password
          }
        });
        setMessage(res.data);
        if (res.data === "Login successful") {
          setIsLoggedIn(true);
        }
      }
    } catch (err) {
      setMessage("An error occurred.");
    }
  };

  if (isLoggedIn) {
    return <Dashboard />;
  }

  return (
    <div className="container">
      <div className="logo">🚗</div>
      <h2>{mode === 'register' ? 'Register' : 'Login'}</h2>

      <form onSubmit={(e) => { e.preventDefault(); submitForm(); }}>
        {mode === 'register' && (
          <>
            <input type="text" name="firstName" placeholder="First Name" onChange={changeHandler} value={form.firstName} />
            <input type="text" name="lastName" placeholder="Last Name" onChange={changeHandler} value={form.lastName} />
            <input type="text" name="username" placeholder="Username" onChange={changeHandler} value={form.username} />
            <input type="email" name="email" placeholder="Email" onChange={changeHandler} value={form.email} />
            <input type="text" name="driversLicense" placeholder="Driver's License" onChange={changeHandler} value={form.driversLicense} />
            <input type="text" name="phoneNumber" placeholder="Phone Number" onChange={changeHandler} value={form.phoneNumber} />
          </>
        )}

        {mode === 'login' && (
          <input type="text" name="email" placeholder="Username or Email" onChange={changeHandler} value={form.email} />
        )}

        <input type="password" name="password" placeholder="Password" onChange={changeHandler} value={form.password} />

        {mode === 'register' && (
          <input type="password" name="confirmPassword" placeholder="Confirm Password" onChange={changeHandler} value={form.confirmPassword} />
        )}

        <button type="submit">
          {mode === 'register' ? 'Register' : 'Login'}
        </button>
      </form>

      {message && <p className="message">{message}</p>}

      <div className="switch-mode">
        {mode === 'register' ? 'Already have an account?' : 'Don’t have an account?'}{' '}
        <button onClick={() => setMode(mode === 'register' ? 'login' : 'register')}>
          {mode === 'register' ? 'Login here' : 'Register here'}
        </button>
      </div>
    </div>
  );
}

export default App;
