const StatusBadge = ({ status }) => {
  const statusStyles = {
    DRAFT: 'badge-draft',
    PENDING_VALIDATION: 'badge-pending',
    VALIDATED: 'badge-validated',
    REFUSED: 'badge-refused',
  };

  const statusLabels = {
    DRAFT: 'Draft',
    PENDING_VALIDATION: 'Pending',
    VALIDATED: 'Validated',
    REFUSED: 'Refused',
  };

  return (
    <span className={`badge ${statusStyles[status] || 'badge-draft'}`}>
      {statusLabels[status] || status}
    </span>
  );
};

export default StatusBadge;
