import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { internshipService, filiereService } from '../services';
import StatusBadge from '../components/StatusBadge';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';
import { FiPlus, FiSearch, FiFilter } from 'react-icons/fi';

const InternshipList = () => {
  const { isAdmin, isTeacher, isStudent } = useAuth();
  const [internships, setInternships] = useState([]);
  const [filieres, setFilieres] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({
    status: '',
    department: '',
    year: '',
    company: '',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [filieresData] = await Promise.all([
        filiereService.getAll(),
      ]);
      setFilieres(filieresData);
      await loadInternships();
    } catch (error) {
      toast.error('Error loading data');
    }
  };

  const loadInternships = async () => {
    setLoading(true);
    try {
      let data;
      if (isStudent()) {
        data = await internshipService.getMy();
      } else if (isTeacher()) {
        data = await internshipService.getDepartment();
      } else {
        data = await internshipService.getAll();
      }
      setInternships(data);
    } catch (error) {
      toast.error('Error loading internships');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    setLoading(true);
    try {
      const data = await internshipService.search(filters);
      setInternships(data);
    } catch (error) {
      toast.error('Error searching internships');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    setFilters({
      ...filters,
      [e.target.name]: e.target.value,
    });
  };

  const clearFilters = () => {
    setFilters({
      status: '',
      department: '',
      year: '',
      company: '',
    });
    loadInternships();
  };

  const statuses = ['DRAFT', 'PENDING_VALIDATION', 'VALIDATED', 'REFUSED'];
  const years = ['L1', 'L2', 'L3', 'M1', 'M2'];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-900">Internships</h2>
        {isStudent() && (
          <Link to="/internships/new" className="btn-primary flex items-center">
            <FiPlus className="mr-2" />
            New Internship
          </Link>
        )}
      </div>

      {/* Filters */}
      {(isAdmin() || isTeacher()) && (
        <div className="card">
          <div className="flex items-center mb-4">
            <FiFilter className="text-gray-400 mr-2" />
            <h3 className="font-medium">Filters</h3>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
            <select
              name="status"
              value={filters.status}
              onChange={handleFilterChange}
              className="input-field"
            >
              <option value="">All Statuses</option>
              {statuses.map((status) => (
                <option key={status} value={status}>
                  {status.replace('_', ' ')}
                </option>
              ))}
            </select>

            <select
              name="department"
              value={filters.department}
              onChange={handleFilterChange}
              className="input-field"
            >
              <option value="">All Departments</option>
              {filieres.map((filiere) => (
                <option key={filiere.id} value={filiere.id}>
                  {filiere.name}
                </option>
              ))}
            </select>

            <select
              name="year"
              value={filters.year}
              onChange={handleFilterChange}
              className="input-field"
            >
              <option value="">All Years</option>
              {years.map((year) => (
                <option key={year} value={year}>
                  {year}
                </option>
              ))}
            </select>

            <div className="relative">
              <FiSearch className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
              <input
                type="text"
                name="company"
                value={filters.company}
                onChange={handleFilterChange}
                placeholder="Company name..."
                className="input-field pl-10"
              />
            </div>

            <div className="flex space-x-2">
              <button onClick={handleSearch} className="btn-primary flex-1">
                Search
              </button>
              <button onClick={clearFilters} className="btn-secondary">
                Clear
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Internships List */}
      <div className="card">
        {loading ? (
          <div className="py-12">
            <Spinner size="lg" />
          </div>
        ) : internships.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-gray-500">No internships found</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b">
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Subject</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Company</th>
                  {!isStudent() && (
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Student</th>
                  )}
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Year</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Status</th>
                  <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Actions</th>
                </tr>
              </thead>
              <tbody>
                {internships.map((internship) => (
                  <tr key={internship.id} className="border-b hover:bg-gray-50">
                    <td className="py-3 px-4">
                      <div>
                        <p className="font-medium text-gray-900">{internship.subject}</p>
                        <p className="text-sm text-gray-500">{internship.city}</p>
                      </div>
                    </td>
                    <td className="py-3 px-4">{internship.companyName}</td>
                    {!isStudent() && (
                      <td className="py-3 px-4">
                        <div>
                          <p className="text-gray-900">{internship.studentName}</p>
                          <p className="text-sm text-gray-500">{internship.studentFiliereName}</p>
                        </div>
                      </td>
                    )}
                    <td className="py-3 px-4">{internship.studentYear}</td>
                    <td className="py-3 px-4">
                      <StatusBadge status={internship.status} />
                    </td>
                    <td className="py-3 px-4">
                      <Link
                        to={`/internships/${internship.id}`}
                        className="text-primary-600 hover:text-primary-700 text-sm"
                      >
                        View
                      </Link>
                      {isStudent() && 
                       (internship.status === 'DRAFT' || internship.status === 'REFUSED') && (
                        <Link
                          to={`/internships/${internship.id}/edit`}
                          className="text-primary-600 hover:text-primary-700 text-sm ml-3"
                        >
                          Edit
                        </Link>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default InternshipList;
