import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { userService, filiereService } from '../services';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';

const UserForm = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEditMode = !!id;

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    role: 'STUDENT',
    filiereId: '',
    year: '',
    departmentIds: [],
  });
  const [filieres, setFilieres] = useState([]);
  const [loading, setLoading] = useState(false);
  const [initialLoading, setInitialLoading] = useState(true);

  useEffect(() => {
    loadInitialData();
  }, [id]);

  const loadInitialData = async () => {
    try {
      const filieresData = await filiereService.getAll();
      setFilieres(filieresData);

      if (isEditMode) {
        const userData = await userService.getById(id);
        setFormData({
          email: userData.email || '',
          password: '',
          firstName: userData.firstName || '',
          lastName: userData.lastName || '',
          role: userData.role || 'STUDENT',
          filiereId: userData.filiereId || '',
          year: userData.year || '',
          departmentIds: userData.departmentIds || [],
        });
      }
    } catch (error) {
      toast.error('Error loading data');
      navigate('/users');
    } finally {
      setInitialLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleDepartmentChange = (e) => {
    const options = e.target.options;
    const selectedIds = [];
    for (let i = 0; i < options.length; i++) {
      if (options[i].selected) {
        selectedIds.push(options[i].value);
      }
    }
    setFormData((prev) => ({
      ...prev,
      departmentIds: selectedIds,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const submitData = { ...formData };
      
      // Remove password if empty in edit mode
      if (isEditMode && !submitData.password) {
        delete submitData.password;
      }

      if (isEditMode) {
        await userService.update(id, submitData);
        toast.success('User updated successfully');
      } else {
        await userService.create(submitData);
        toast.success('User created successfully');
      }
      navigate('/users');
    } catch (error) {
      const message = error.response?.data?.message || 'Error saving user';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  const years = ['L1', 'L2', 'L3', 'M1', 'M2'];

  if (initialLoading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spinner size="lg" />
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto">
      <h2 className="text-2xl font-bold text-gray-900 mb-6">
        {isEditMode ? 'Edit User' : 'New User'}
      </h2>

      <div className="card">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                First Name *
              </label>
              <input
                type="text"
                name="firstName"
                value={formData.firstName}
                onChange={handleChange}
                className="input-field"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Last Name *
              </label>
              <input
                type="text"
                name="lastName"
                value={formData.lastName}
                onChange={handleChange}
                className="input-field"
                required
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Email *
            </label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className="input-field"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Password {isEditMode ? '(leave empty to keep current)' : '*'}
            </label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              className="input-field"
              minLength={6}
              required={!isEditMode}
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Role *
            </label>
            <select
              name="role"
              value={formData.role}
              onChange={handleChange}
              className="input-field"
              disabled={isEditMode}
            >
              <option value="STUDENT">Student</option>
              <option value="TEACHER">Teacher</option>
              <option value="ADMIN">Admin</option>
            </select>
          </div>

          {/* Student-specific fields */}
          {formData.role === 'STUDENT' && (
            <>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Department *
                </label>
                <select
                  name="filiereId"
                  value={formData.filiereId}
                  onChange={handleChange}
                  className="input-field"
                  required
                >
                  <option value="">Select department</option>
                  {filieres.map((filiere) => (
                    <option key={filiere.id} value={filiere.id}>
                      {filiere.name} ({filiere.level})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Year *
                </label>
                <select
                  name="year"
                  value={formData.year}
                  onChange={handleChange}
                  className="input-field"
                  required
                >
                  <option value="">Select year</option>
                  {years.map((year) => (
                    <option key={year} value={year}>
                      {year}
                    </option>
                  ))}
                </select>
              </div>
            </>
          )}

          {/* Teacher-specific fields */}
          {formData.role === 'TEACHER' && (
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Departments (hold Ctrl/Cmd to select multiple)
              </label>
              <select
                multiple
                name="departmentIds"
                value={formData.departmentIds}
                onChange={handleDepartmentChange}
                className="input-field min-h-[120px]"
              >
                {filieres.map((filiere) => (
                  <option key={filiere.id} value={filiere.id}>
                    {filiere.name} ({filiere.level})
                  </option>
                ))}
              </select>
            </div>
          )}

          <div className="flex justify-end space-x-4 pt-4">
            <button
              type="button"
              onClick={() => navigate('/users')}
              className="btn-secondary"
              disabled={loading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="btn-primary"
              disabled={loading}
            >
              {loading ? 'Saving...' : isEditMode ? 'Update' : 'Create'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default UserForm;
