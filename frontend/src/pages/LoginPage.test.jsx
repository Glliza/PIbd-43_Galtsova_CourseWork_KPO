import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import { BrowserRouter } from 'react-router-dom';
import LoginPage from './LoginPage';
import api from '../api';

// Мокаем axios (чтобы тест не делал реальных запросов)
vi.mock('../api');

describe('LoginPage', () => {
  it('должен рендерить форму входа', () => {
    render(
      <BrowserRouter>
        <LoginPage />
      </BrowserRouter>,
    );

    expect(screen.getByText('Вход в систему')).toBeInTheDocument();
    expect(screen.getByLabelText('Логин')).toBeInTheDocument();
    expect(screen.getByLabelText('Пароль')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Войти' })).toBeInTheDocument();
  });

  it('должен успешно логинить и сохранять токен', async () => {
    // Говорим моку, что сервер вернет токен
    api.post.mockResolvedValue({ data: { token: 'fake-jwt-token' } });

    render(
      <BrowserRouter>
        <LoginPage />
      </BrowserRouter>,
    );

    // Заполняем поля
    fireEvent.change(screen.getByLabelText('Логин'), {
      target: { value: 'admin' },
    });
    fireEvent.change(screen.getByLabelText('Пароль'), {
      target: { value: '123' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Войти' }));

    // Ждем, пока запрос выполнится
    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/auth/login', {
        username: 'admin',
        password: '123',
      });
      // Проверяем, что токен сохранился в localStorage
      expect(localStorage.getItem('token')).toBe('fake-jwt-token');
    });
  });

  it('должен показывать ошибку при неверном пароле', async () => {
    // Говорим моку, что сервер вернет ошибку
    api.post.mockRejectedValue(new Error('Unauthorized'));

    render(
      <BrowserRouter>
        <LoginPage />
      </BrowserRouter>,
    );

    fireEvent.change(screen.getByLabelText('Логин'), {
      target: { value: 'admin' },
    });
    fireEvent.change(screen.getByLabelText('Пароль'), {
      target: { value: 'wrong' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Войти' }));

    await waitFor(() => {
      expect(screen.getByText('Неверный логин или пароль')).toBeInTheDocument();
    });
  });
});
