import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AdminUserCreation } from './components/AdminUserCreation';
import { DataDeposit } from './components/DataDeposit';
import { DeleteData } from './components/DeleteData';
import { useAuth } from './hooks/useAuth';
import './styles/common.css';

type ActiveView = 'upload' | 'delete' | 'create-user' | null;

function App() {
  const [activeView, setActiveView] = useState<ActiveView>(null);
  const { isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const toggleView = (view: Exclude<ActiveView, null>) => {
    setActiveView((currentView) => (currentView === view ? null : view));
  };

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <>
      <div className="header">
        <h1>Data NoCenter</h1>
        <div className="right-header">
          {(activeView === 'delete' || activeView === null || activeView === 'create-user') && (
            <button onClick={() => toggleView('upload')}>Upload Data</button>
          )}
          {(activeView === 'upload' || activeView === null || activeView === 'create-user') && (
            <button onClick={() => toggleView('delete')}>Delete Data</button>
          )}
          {isAdmin && activeView !== 'create-user' && (
            <button onClick={() => toggleView('create-user')}>Create User</button>
          )}
          <button onClick={handleLogout}>Logout</button>
        </div>
      </div>
      {activeView === 'delete' && <DeleteData />}
      {activeView === 'upload' && <DataDeposit />}
      {activeView === 'create-user' && isAdmin && <AdminUserCreation />}
    </>
  );
}

export default App;