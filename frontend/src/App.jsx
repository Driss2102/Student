import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';

// Pages
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import InternshipList from './pages/InternshipList';
import InternshipForm from './pages/InternshipForm';
import InternshipDetail from './pages/InternshipDetail';
import UserList from './pages/UserList';
import UserForm from './pages/UserForm';
import FiliereList from './pages/FiliereList';
import FiliereForm from './pages/FiliereForm';
import Profile from './pages/Profile';
import Attestation from './pages/Attestation';

function App() {
  return (
    <AuthProvider>
      <Router>
        <ToastContainer
          position="top-right"
          autoClose={3000}
          hideProgressBar={false}
          newestOnTop
          closeOnClick
          rtl={false}
          pauseOnFocusLoss
          draggable
          pauseOnHover
          theme="light"
        />
        <Routes>
          {/* Public Routes */}
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          
          {/* Protected Routes */}
          <Route path="/" element={
            <ProtectedRoute>
              <Layout />
            </ProtectedRoute>
          }>
            <Route index element={<Dashboard />} />
            <Route path="dashboard" element={<Dashboard />} />
            
            {/* Internship Routes */}
            <Route path="internships" element={<InternshipList />} />
            <Route path="internships/new" element={
              <ProtectedRoute allowedRoles={['STUDENT']}>
                <InternshipForm />
              </ProtectedRoute>
            } />
            <Route path="internships/:id" element={<InternshipDetail />} />
            <Route path="internships/:id/edit" element={<InternshipForm />} />
            
            {/* User Management (Admin only) */}
            <Route path="users" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <UserList />
              </ProtectedRoute>
            } />
            <Route path="users/new" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <UserForm />
              </ProtectedRoute>
            } />
            <Route path="users/:id/edit" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <UserForm />
              </ProtectedRoute>
            } />
            
            {/* Filiere Management (Admin only) */}
            <Route path="filieres" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <FiliereList />
              </ProtectedRoute>
            } />
            <Route path="filieres/new" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <FiliereForm />
              </ProtectedRoute>
            } />
            <Route path="filieres/:id/edit" element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <FiliereForm />
              </ProtectedRoute>
            } />
            
            {/* Profile */}
            <Route path="profile" element={<Profile />} />
            
            {/* Attestation - Available to all authenticated users */}
            <Route path="attestation" element={<Attestation />} />
          </Route>
          
          {/* Redirect unknown routes */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
