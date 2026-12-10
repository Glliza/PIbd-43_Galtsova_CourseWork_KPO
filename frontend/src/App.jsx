import {
  Routes,
  Route,
  Link,
  useLocation,
  Navigate,
  useNavigate,
} from 'react-router-dom';
import CabinetsPage from './pages/CabinetsPage';
import DevicesPage from './pages/DevicesPage';
import InventoryPage from './pages/InventoryPage';
import LoginPage from './pages/LoginPage';
import './App.css';

// Компонент-обертка для защиты маршрутов
const ProtectedRoute = ({ children }) => {
  const token = localStorage.getItem('token');
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return children;
};

const AppLayout = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const isLoginPage = location.pathname === '/login';

  const handleLogout = () => {
    localStorage.removeItem('token');
    navigate('/login');
  };

  // Если мы на странице логина, показываем только её (без меню)
  if (isLoginPage) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>
    );
  }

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
        <div
          className="user-profile"
          style={{ cursor: 'pointer' }}
          onClick={handleLogout}
        >
          Administrator [→]
        </div>
      </header>

      {/* Контент страниц (защищенный) */}
      <Routes>
        <Route
          path="/"
          element={
            <ProtectedRoute>
              <CabinetsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/cabinets"
          element={
            <ProtectedRoute>
              <CabinetsPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/devices"
          element={
            <ProtectedRoute>
              <DevicesPage />
            </ProtectedRoute>
          }
        />
        <Route
          path="/inventory"
          element={
            <ProtectedRoute>
              <InventoryPage />
            </ProtectedRoute>
          }
        />
      </Routes>
    </div>
  );
};

// Сам компонент App теперь просто возвращает Layout.
// Роутер (BrowserRouter) мы вынесем в main.jsx
const App = () => <AppLayout />;

export default App;
