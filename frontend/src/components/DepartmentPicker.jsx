// 1) Bölüm düğmeleri.
// Bu bileşen kendi içinde veri tutmaz: neyi göstereceğini ve tıklanınca ne olacağını
// üst bileşenden (AppointmentPage) "props" olarak alır.
function DepartmentPicker({ departments, selectedId, onSelect }) {
  return (
    <div className="chips">
      {departments.map((dep) => (
        <button
          key={dep.id}
          type="button"
          className={dep.id === selectedId ? 'chip selected' : 'chip'}
          title={dep.description}
          onClick={() => onSelect(dep.id)}
        >
          {dep.name}
        </button>
      ))}
    </div>
  )
}

export default DepartmentPicker
