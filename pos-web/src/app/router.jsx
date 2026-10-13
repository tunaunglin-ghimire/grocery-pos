import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import PosApp from './PosApp.jsx'

function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/*" element={<PosApp />} />
      </Routes>
    </BrowserRouter>
  )
}

export default AppRouter