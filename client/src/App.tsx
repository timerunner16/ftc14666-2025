import { useState } from 'react'
import './App.css'

function App() {
  const [count, setCount] = useState(0)

  return (
    <>
      <h1>Auto Editor</h1>
      <div className="card">
        <button onClick={() => setCount((count) => count + 1)}>
          count is {count}
        </button>
        <p>
          It would be <code>so cool</code> if this worked
        </p>
      </div>
      <p className="read-the-docs">
        stuff will come in here later
      </p>
    </>
  )
}

export default App
