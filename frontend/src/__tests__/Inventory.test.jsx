import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import InventoryPage from '../pages/InventoryPage';
import api from '../api';

vi.mock('../api');

describe('Инвентаризация', () => {
  it('Старт новой инвентаризации', async () => {
    api.get.mockImplementation((url) => {
      if (url === '/inventories/active')
        return Promise.reject(new Error('No active'));
      return Promise.resolve({ data: [] });
    });
    api.post.mockResolvedValue({ data: { id: 1, items: [] } });

    render(<InventoryPage />);
    fireEvent.click(await screen.findByText('Провести новую инвентаризацию'));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/inventories/start');
    });
  });

  it('Отметка наличия (галочка)', async () => {
    api.get.mockImplementation((url) => {
      if (url === '/inventories/active')
        return Promise.resolve({
          data: {
            id: 1,
            items: [{ itemId: 10, deviceName: 'Принтер', checked: false }],
          },
        });
      if (url === '/inventories/history') return Promise.resolve({ data: [] });
      return Promise.resolve({ data: [] });
    });
    api.put.mockResolvedValue({ data: {} });

    render(<InventoryPage />);
    const checkbox = await screen.findByRole('checkbox');
    fireEvent.click(checkbox);

    await waitFor(() => {
      expect(api.put).toHaveBeenCalledWith(
        '/inventories/items/10?isChecked=true',
      );
    });
  });
});
