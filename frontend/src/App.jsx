import React from 'react';
import {
  BrowserRouter as Router,
  Routes,
  Route,
  Link,
  useLocation,
} from 'react-router-dom';
import CabinetsPage from './pages/CabinetsPage';
import DevicesPage from './pages/DevicesPage';
import InventoryPage from './pages/InventoryPage';
import './App.css';

const AppLayout = () => {
  const location = useLocation();

  return (
    <div>
      {/* Верхняя панель */}
      <header className="navbar">
        <div className="logo">
          Device
          <br />
          Manager
        </div>
        <nav className="nav-links">
          <Link
            to="/cabinets"
            className={
              location.pathname === '/cabinets' || location.pathname === '/'
                ? 'active'
                : ''
            }
          >
            Cabinets
          </Link>
          <Link
            to="/devices"
            className={location.pathname === '/devices' ? 'active' : ''}
          >
            Devices
          </Link>
          <Link
            to="/inventory"
            className={location.pathname === '/inventory' ? 'active' : ''}
          >
            Inventarization
          </Link>
        </nav>
        <div className="user-profile">Administrator [→]</div>
      </header>

      {/* Контент страниц */}
      <Routes>
        <Route path="/" element={<CabinetsPage />} />
        <Route path="/cabinets" element={<CabinetsPage />} />
        <Route path="/devices" element={<DevicesPage />} />
        <Route path="/inventory" element={<InventoryPage />} />
      </Routes>
    </div>
  );
};

const App = () => (
  <Router>
    <AppLayout />
  </Router>
);

export default App;
