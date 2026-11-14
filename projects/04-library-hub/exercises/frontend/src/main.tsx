// ЭТАП 8. Фронтенд Library Hub. Это заготовка: Vite, React и React Router уже подключены.
// Что должно получиться — SPEC.md, раздел «Фронтенд»; как подступиться — MILESTONES.md, этап 8.
// Клиент API, хранение токена и реакцию на 401 можно взять из главы 13.
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';

function App() {
  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', maxWidth: 720, margin: '32px auto' }}>
      <h1>Library Hub</h1>
      <p>Твой фронтенд здесь ↓</p>
    </main>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
