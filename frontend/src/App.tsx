import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import { RequireAuth } from './auth/RequireAuth';
import { RequireRole } from './auth/RequireRole';
import { Layout } from './components/Layout';
import { CambiarClave } from './pages/CambiarClave';
import { Catalogo } from './pages/Catalogo';
import { EmpleadoDetalle } from './pages/EmpleadoDetalle';
import { EmpleadoEditar } from './pages/EmpleadoEditar';
import { EmpleadoEstado } from './pages/EmpleadoEstado';
import { EmpleadoNuevo } from './pages/EmpleadoNuevo';
import { EmpleadosLista } from './pages/EmpleadosLista';
import { Login } from './pages/Login';
import { MiPerfil } from './pages/MiPerfil';
import { NotFound } from './pages/NotFound';
import { OlvideClave } from './pages/OlvideClave';
import { PropiedadDetalle } from './pages/PropiedadDetalle';
import { PropiedadEditar } from './pages/PropiedadEditar';
import { PropiedadHistorial } from './pages/PropiedadHistorial';
import { PropiedadNueva } from './pages/PropiedadNueva';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Navigate to="/catalogo" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/olvide-clave" element={<OlvideClave />} />

          {/* Rutas públicas dentro del Layout (RF45, RF46) */}
          <Route element={<Layout />}>
            <Route path="/catalogo" element={<Catalogo />} />
            <Route path="/propiedades/:id" element={<PropiedadDetalle />} />

            {/* Rutas protegidas (requieren sesión) */}
            <Route element={<RequireAuth />}>
              <Route path="/propiedades/nueva" element={<PropiedadNueva />} />
              <Route path="/propiedades/:id/editar" element={<PropiedadEditar />} />
              <Route path="/propiedades/:id/historial" element={<PropiedadHistorial />} />
              <Route path="/perfil" element={<MiPerfil />} />
              <Route path="/perfil/clave" element={<CambiarClave />} />

              <Route element={<RequireRole rol="GERENTE" />}>
                <Route path="/personal" element={<EmpleadosLista />} />
                <Route path="/personal/nuevo" element={<EmpleadoNuevo />} />
                <Route path="/personal/:id" element={<EmpleadoDetalle />} />
                <Route path="/personal/:id/editar" element={<EmpleadoEditar />} />
                <Route path="/personal/:id/estado" element={<EmpleadoEstado />} />
              </Route>
            </Route>

            <Route path="*" element={<NotFound />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
