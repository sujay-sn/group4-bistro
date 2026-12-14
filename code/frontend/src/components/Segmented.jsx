// A group of options where exactly one is picked, such as dine-in or takeout.
// options: [{ key, name, detail }]. Uses radio inputs, so arrow keys move between options.
export default function Segmented({ name, legend, options, value, onChange, tag }) {
  return (
    <fieldset className="segmented">
      <legend className="segmented__legend">
        {legend}
        {tag}
      </legend>
      <div className="segmented__options">
        {options.map((option) => (
          <label key={option.key} className={`segmented__option${value === option.key ? ' is-on' : ''}`}>
            <input
              type="radio"
              name={name}
              value={option.key}
              checked={value === option.key}
              onChange={() => onChange(option.key)}
            />
            <span className="segmented__name">{option.name}</span>
            {option.detail && <span className="segmented__detail">{option.detail}</span>}
          </label>
        ))}
      </div>
    </fieldset>
  )
}
