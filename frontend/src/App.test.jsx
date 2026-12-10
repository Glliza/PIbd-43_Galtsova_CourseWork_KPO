import { render, screen } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import App from './App';

// Мокаем страницы, чтобы не рендерить их тяжелые компоненты
vi.mock('./pages/CabinetsPage', () => ({
  default: () => <div>Страница Кабинетов</div>,
}));
vi.mock('./pages/LoginPage', () => ({
  default: () => <div>Страница Логина</div>,
}));

describe('Защита маршрутов (App)', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('должен перенаправлять на логин, если нет токена', () => {
    render(
      <MemoryRouter initialEntries={['/']}>
        <App />
      </MemoryRouter>,
    );

    expect(screen.getByText('Страница Логина')).toBeInTheDocument();
  });

  it('должен пускать на страницу кабинетов, если токен есть', () => {
    localStorage.setItem('token', 'fake-token');

    render(
      <MemoryRouter initialEntries={['/cabinets']}>
        <App />
      </MemoryRouter>,
    );

    expect(screen.getByText('Страница Кабинетов')).toBeInTheDocument();
  });
});
