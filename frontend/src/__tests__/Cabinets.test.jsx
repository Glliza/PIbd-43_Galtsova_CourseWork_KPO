import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import CabinetsPage from '../pages/CabinetsPage';
import api from '../api';

vi.mock('../api');

describe('Управление кабинетами', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('Отображение списка кабинетов', async () => {
    api.get.mockResolvedValue({
      data: [{ id: 1, name: '101', description: 'Этаж 1', capacity: 20 }],
    });

    render(<CabinetsPage />);

    expect(await screen.findByText('101')).toBeInTheDocument();
    expect(screen.getByText('Этаж 1')).toBeInTheDocument();
  });

  it('Создание нового кабинета', async () => {
    api.get.mockResolvedValue({ data: [] });
    api.post.mockResolvedValue({ data: { id: 2, name: '102' } });

    render(<CabinetsPage />);

    fireEvent.click(screen.getByText('Добавить кабинет'));
    fireEvent.change(screen.getByLabelText('Название кабинета'), {
      target: { value: '102' },
    });
    fireEvent.change(screen.getByLabelText('Вместимость'), {
      target: { value: 15 },
    });
    fireEvent.click(screen.getByText('Подтвердить'));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith(
        '/cabinets',
        expect.objectContaining({ name: '102' }),
      );
    });
  });

  it('Удаление кабинета', async () => {
    window.confirm = vi.fn(() => true);
    api.get.mockResolvedValue({ data: [{ id: 1, name: '101' }] });

    render(<CabinetsPage />);

    const deleteIcon = await screen.findByTitle('Удалить');
    fireEvent.click(deleteIcon);

    await waitFor(() => {
      expect(api.delete).toHaveBeenCalledWith('/cabinets/1');
    });
  });
});
