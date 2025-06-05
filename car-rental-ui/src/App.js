import { Routes, Route } from 'react-router-dom';
import Dashboard from './Dashboard';
import PaymentPage from './PaymentPage';
import AdminLogin from './AdminLogin';
import AdminDashboard from './AdminDashboard';
import InsertForm from './InsertForm';
import ViewRecords from './ViewRecords'; 
import UpdateForm from './UpdateForm';// Add this import if not present
import UpdateRecords from './UpdateRecords';
import AdminInsights from './AdminInsights';
import DeleteRecords from './DeleteRecords';
import RentalHistory from './RentalHistory';
import RentalHistoryWrapper from './RentalHistoryWrapper';
import { useState } from 'react';
import axios from 'axios';
import './App.css';


function App() {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({
    firstName: '', lastName: '', username: '', email: '',
    password: '', confirmPassword: '', driversLicense: '', phoneNumber: ''
  });
  const [message, setMessage] = useState('');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [showLoginForm, setShowLoginForm] = useState(false);
  const [user, setUser] = useState('');
  const [customerId, setCustomerId] = useState('');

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
          setShowLoginForm(false);
          setUser(form.username || form.email);

          // 🧠 Smart lookup
          const loginId = form.email || form.username;
          const lookupKey = loginId.includes('@') ? 'email' : 'username';
          const customerRes = await axios.get(`http://localhost:8080/customers/lookup/${loginId}`);

          setCustomerId(customerRes.data.id || customerRes.data._id);  // _id if your backend uses MongoDB default
        }
      }
    } catch (err) {
      console.error(err);
      setMessage("An error occurred.");
    }
  };

  const handleLoginClick = () => {
    setShowLoginForm(true);
  };

  const handleLogoutClick = () => {
    setIsLoggedIn(false);
    setUser('');
    setCustomerId('');
  };

  return (
    <div className="App">
      <Routes>
        <Route path="/" element={
          showLoginForm && !isLoggedIn ? (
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
          ) : (
            <Dashboard
              isLoggedIn={isLoggedIn}
              user={user}
              customerId={customerId}
              onLoginClick={handleLoginClick}
              onLogoutClick={handleLogoutClick}
            />
          )
        } />
        <Route path="/payment" element={<PaymentPage />} />
        <Route path="/admin-login" element={<AdminLogin />} />
        <Route path="/admin-dashboard" element={<AdminDashboard />} />
        <Route path="/admin-insert/:collection" element={<InsertForm />} />
        <Route path="/admin-view/:collection" element={<ViewRecords />} />
        <Route path="/admin-update/:collection" element={<UpdateRecords />} /> 
        <Route path="/admin-update/:collection/:id" element={<UpdateForm />} />
        <Route path="/admin-insights" element={<AdminInsights />} />
        <Route path="/admin-delete/:collection" element={<DeleteRecords />} />
        <Route path="/rental-history" element={<RentalHistory />} />
        <Route path="/rental-history" element={<RentalHistoryWrapper />} />
      </Routes>
    </div>
  );
}

export default App;
