import { dayName, monthName, toIsoDate } from '../utils/date'

// 3) 7 günlük tarih şeridi.
// days: [{ date: Date, closed: boolean, closedLabel: string }]
function DateStrip({ days, selectedDate, onSelect, onPrev, onNext, canGoPrev, canGoNext }) {
  return (
    <div className="date-strip">
      <button type="button" className="arrow" onClick={onPrev} disabled={!canGoPrev} aria-label="Önceki hafta">
        ‹
      </button>

      <div className="days">
        {days.map(({ date, closed, closedLabel }) => {
          const iso = toIsoDate(date)
          const classes = ['day']
          if (closed) classes.push('closed')
          if (iso === selectedDate) classes.push('selected')

          return (
            <button
              key={iso}
              type="button"
              className={classes.join(' ')}
              disabled={closed}
              title={closed ? closedLabel : undefined}
              onClick={() => onSelect(iso)}
            >
              <span>{dayName(date)}</span>
              <strong>{date.getDate()}</strong>
              <span>{closed ? closedLabel : monthName(date)}</span>
            </button>
          )
        })}
      </div>

      <button type="button" className="arrow" onClick={onNext} disabled={!canGoNext} aria-label="Sonraki hafta">
        ›
      </button>
    </div>
  )
}

export default DateStrip
