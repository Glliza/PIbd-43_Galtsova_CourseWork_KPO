import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { BrowserRouter } from 'react-router-dom';
import LoginPage from '../pages/LoginPage'; // Обратите внимание на путь (на уровень выше)
import api from '../api';

vi.mock('../api');

describe('Аутентификация', () => {
  it('Отправка данных формы и сохранение JWT-токена в localStorage', async () => {
    api.post.mockResolvedValue({ data: { token: 'fake-token' } });

    render(
      <BrowserRouter>
        <LoginPage />
      </BrowserRouter>,
    );

    fireEvent.change(screen.getByLabelText('Логин'), {
      target: { value: 'admin' },
    });
    fireEvent.change(screen.getByLabelText('Пароль'), {
      target: { value: '123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Войти' }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/auth/login', {
        username: 'admin',
        password: '123',
      });
      expect(localStorage.getItem('token')).toBe('fake-token');
    });
  });
});
