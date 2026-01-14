import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { internshipService } from '../services';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';

const InternshipForm = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isStudent } = useAuth();
  const isEditMode = !!id;

  const [formData, setFormData] = useState({
    subject: '',
    description: '',
    companyName: '',
    city: '',
    startDate: '',
    endDate: '',
  });
  const [loading, setLoading] = useState(false);
  const [initialLoading, setInitialLoading] = useState(isEditMode);

  useEffect(() => {
    if (isEditMode) {
      loadInternship();
    }
  }, [id]);

  const loadInternship = async () => {
    try {
      const data = await internshipService.getById(id);
      
      // Check if student can edit
      if (isStudent() && data.status !== 'DRAFT' && data.status !== 'REFUSED') {
        toast.error('You can only edit internships in DRAFT or REFUSED status');
        navigate('/internships');
        return;
      }
      
      setFormData({
        subject: data.subject || '',
        description: data.description || '',
        companyName: data.companyName || '',
        city: data.city || '',
        startDate: data.startDate || '',
        endDate: data.endDate || '',
      });
    } catch (error) {
      toast.error('Error loading internship');
      navigate('/internships');
    } finally {
      setInitialLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      if (isEditMode) {
        await internshipService.update(id, formData);
        toast.success('Internship updated successfully');
      } else {
        await internshipService.create(formData);
        toast.success('Internship created successfully');
      }
      navigate('/internships');
    } catch (error) {
      const message = error.response?.data?.message || 'Error saving internship';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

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
        {isEditMode ? 'Edit Internship' : 'New Internship'}
      </h2>

      <div className="card">
        <form onSubmit={handleSubmit} className="space-y-6">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Subject *
            </label>
            <input
              type="text"
              name="subject"
              value={formData.subject}
              onChange={handleChange}
              className="input-field"
              placeholder="e.g., Web Development Internship"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Description *
            </label>
            <textarea
              name="description"
              value={formData.description}
              onChange={handleChange}
              className="input-field min-h-[120px]"
              placeholder="Describe the internship tasks and objectives..."
              required
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Company Name *
              </label>
              <input
                type="text"
                name="companyName"
                value={formData.companyName}
                onChange={handleChange}
                className="input-field"
                placeholder="e.g., Tech Corp"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                City *
              </label>
              <input
                type="text"
                name="city"
                value={formData.city}
                onChange={handleChange}
                className="input-field"
                placeholder="e.g., Casablanca"
                required
              />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Start Date *
              </label>
              <input
                type="date"
                name="startDate"
                value={formData.startDate}
                onChange={handleChange}
                className="input-field"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                End Date *
              </label>
              <input
                type="date"
                name="endDate"
                value={formData.endDate}
                onChange={handleChange}
                className="input-field"
                required
              />
            </div>
          </div>

          <div className="flex justify-end space-x-4 pt-4">
            <button
              type="button"
              onClick={() => navigate('/internships')}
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

export default InternshipForm;
