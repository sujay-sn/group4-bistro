import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// Fonts are bundled with the app, so the demo works without an internet connection.
import '@fontsource-variable/big-shoulders-display'
import '@fontsource-variable/atkinson-hyperlegible-next'
import '@fontsource-variable/martian-mono/wdth.css'
import './styles/tokens.css'
import './styles/base.css'
import './styles/components.css'
import './styles/ticket.css'
import './styles/pages.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
