import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { statsService, internshipService } from '../services';
import StatCard from '../components/StatCard';
import StatusBadge from '../components/StatusBadge';
import Spinner from '../components/Spinner';
import { toast } from 'react-toastify';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
} from 'chart.js';
import { Bar, Doughnut } from 'react-chartjs-2';
import {
  FiFileText,
  FiCheckCircle,
  FiClock,
  FiXCircle,
  FiUsers,
  FiPlus,
} from 'react-icons/fi';

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
);

const Dashboard = () => {
  const { user, isAdmin, isTeacher, isStudent } = useAuth();
  const [stats, setStats] = useState(null);
  const [internships, setInternships] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      if (isAdmin() || isTeacher()) {
        const statsData = await statsService.getStats();
        setStats(statsData);
      }

      if (isStudent()) {
        const myInternships = await internshipService.getMy();
        setInternships(myInternships);
      } else if (isTeacher()) {
        const pendingInternships = await internshipService.getPending();
        setInternships(pendingInternships);
      }
    } catch (error) {
      toast.error('Error loading dashboard data');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <Spinner size="lg" />
      </div>
    );
  }

  // Admin Dashboard
  if (isAdmin()) {
    const statusChartData = {
      labels: ['Draft', 'Pending', 'Validated', 'Refused'],
      datasets: [
        {
          data: [
            stats?.draftCount || 0,
            stats?.pendingCount || 0,
            stats?.validatedCount || 0,
            stats?.refusedCount || 0,
          ],
          backgroundColor: [
            'rgba(156, 163, 175, 0.8)',
            'rgba(251, 191, 36, 0.8)',
            'rgba(34, 197, 94, 0.8)',
            'rgba(239, 68, 68, 0.8)',
          ],
          borderColor: [
            'rgb(156, 163, 175)',
            'rgb(251, 191, 36)',
            'rgb(34, 197, 94)',
            'rgb(239, 68, 68)',
          ],
          borderWidth: 1,
        },
      ],
    };

    const departmentChartData = {
      labels: Object.keys(stats?.countByDepartment || {}),
      datasets: [
        {
          label: 'Internships by Department',
          data: Object.values(stats?.countByDepartment || {}),
          backgroundColor: 'rgba(59, 130, 246, 0.8)',
          borderColor: 'rgb(59, 130, 246)',
          borderWidth: 1,
        },
      ],
    };

    return (
      <div className="space-y-6">
        <h2 className="text-2xl font-bold text-gray-900">Admin Dashboard</h2>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard
            title="Total Internships"
            value={stats?.totalInternships || 0}
            icon={FiFileText}
            color="primary"
          />
          <StatCard
            title="Validated"
            value={stats?.validatedCount || 0}
            icon={FiCheckCircle}
            color="green"
          />
          <StatCard
            title="Pending"
            value={stats?.pendingCount || 0}
            icon={FiClock}
            color="yellow"
          />
          <StatCard
            title="Refused"
            value={stats?.refusedCount || 0}
            icon={FiXCircle}
            color="red"
          />
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <StatCard
            title="Total Students"
            value={stats?.totalStudents || 0}
            icon={FiUsers}
            color="blue"
          />
          <StatCard
            title="Total Teachers"
            value={stats?.totalTeachers || 0}
            icon={FiUsers}
            color="primary"
          />
        </div>

        {/* Charts */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Internships by Status</h3>
            <div className="h-64">
              <Doughnut
                data={statusChartData}
                options={{
                  responsive: true,
                  maintainAspectRatio: false,
                  plugins: {
                    legend: {
                      position: 'bottom',
                    },
                  },
                }}
              />
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-semibold mb-4">Internships by Department</h3>
            <div className="h-64">
              <Bar
                data={departmentChartData}
                options={{
                  responsive: true,
                  maintainAspectRatio: false,
                  plugins: {
                    legend: {
                      display: false,
                    },
                  },
                  scales: {
                    y: {
                      beginAtZero: true,
                    },
                  },
                }}
              />
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Teacher Dashboard
  if (isTeacher()) {
    return (
      <div className="space-y-6">
        <h2 className="text-2xl font-bold text-gray-900">Teacher Dashboard</h2>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard
            title="Pending Validations"
            value={internships.length}
            icon={FiClock}
            color="yellow"
          />
          <StatCard
            title="Total Internships"
            value={stats?.totalInternships || 0}
            icon={FiFileText}
            color="primary"
          />
          <StatCard
            title="Validated"
            value={stats?.validatedCount || 0}
            icon={FiCheckCircle}
            color="green"
          />
          <StatCard
            title="Refused"
            value={stats?.refusedCount || 0}
            icon={FiXCircle}
            color="red"
          />
        </div>

        {/* Pending Validations List */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold">Pending Validations</h3>
            <Link to="/internships" className="text-primary-600 hover:text-primary-700 text-sm">
              View All
            </Link>
          </div>

          {internships.length === 0 ? (
            <p className="text-gray-500 text-center py-8">No pending validations</p>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Subject</th>
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Student</th>
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Company</th>
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Status</th>
                    <th className="text-left py-3 px-4 text-sm font-medium text-gray-500">Action</th>
                  </tr>
                </thead>
                <tbody>
                  {internships.slice(0, 5).map((internship) => (
                    <tr key={internship.id} className="border-b hover:bg-gray-50">
                      <td className="py-3 px-4">{internship.subject}</td>
                      <td className="py-3 px-4">{internship.studentName}</td>
                      <td className="py-3 px-4">{internship.companyName}</td>
                      <td className="py-3 px-4">
                        <StatusBadge status={internship.status} />
                      </td>
                      <td className="py-3 px-4">
                        <Link
                          to={`/internships/${internship.id}`}
                          className="text-primary-600 hover:text-primary-700 text-sm"
                        >
                          Review
                        </Link>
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
  }

  // Student Dashboard
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-900">My Dashboard</h2>
        <Link to="/internships/new" className="btn-primary flex items-center">
          <FiPlus className="mr-2" />
          New Internship
        </Link>
      </div>

      {/* Current Internship Status */}
      {internships.length === 0 ? (
        <div className="card text-center py-12">
          <FiFileText className="w-16 h-16 text-gray-300 mx-auto mb-4" />
          <h3 className="text-lg font-medium text-gray-900 mb-2">No Internships Yet</h3>
          <p className="text-gray-500 mb-4">
            Start by creating your first internship proposal
          </p>
          <Link to="/internships/new" className="btn-primary inline-flex items-center">
            <FiPlus className="mr-2" />
            Create Internship
          </Link>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {internships.map((internship) => (
            <div key={internship.id} className="card">
              <div className="flex items-start justify-between mb-4">
                <div>
                  <h3 className="font-semibold text-gray-900">{internship.subject}</h3>
                  <p className="text-sm text-gray-500">{internship.companyName}</p>
                </div>
                <StatusBadge status={internship.status} />
              </div>
              <p className="text-sm text-gray-600 mb-4 line-clamp-2">
                {internship.description}
              </p>
              {internship.refusalReason && (
                <div className="bg-red-50 text-red-700 text-sm p-3 rounded-lg mb-4">
                  <strong>Refusal Reason:</strong> {internship.refusalReason}
                </div>
              )}
              <div className="flex items-center justify-between text-sm">
                <span className="text-gray-500">
                  {internship.city} • {new Date(internship.startDate).toLocaleDateString()}
                </span>
                <Link
                  to={`/internships/${internship.id}`}
                  className="text-primary-600 hover:text-primary-700"
                >
                  View Details
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Dashboard;
