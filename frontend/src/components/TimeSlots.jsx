// 4) Seçilen günün saatleri. Dolu saatler üstü çizili ve tıklanamaz.
// slots: [{ time: "09:00", available: true }]
function TimeSlots({ slots, selectedTime, onSelect }) {
  if (slots.length === 0) {
    return <p className="muted">Bu gün için boş saat kalmadı.</p>
  }

  return (
    <div className="chips">
      {slots.map(({ time, available }) => {
        const classes = ['chip']
        if (!available) classes.push('booked')
        if (time === selectedTime) classes.push('selected')

        return (
          <button
            key={time}
            type="button"
            className={classes.join(' ')}
            disabled={!available}
            onClick={() => onSelect(time)}
          >
            {time}
          </button>
        )
      })}
    </div>
  )
}

export default TimeSlots
