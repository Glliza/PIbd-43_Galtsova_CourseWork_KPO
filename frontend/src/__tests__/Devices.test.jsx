import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { describe, it, expect, vi } from 'vitest';
import DevicesPage from '../pages/DevicesPage';
import api from '../api';

vi.mock('../api');

describe('Управление техникой', () => {
  it('Отображение списка техники', async () => {
    api.get.mockImplementation((url) => {
      if (url === '/devices')
        return Promise.resolve({
          data: [
            {
              id: 1,
              name: 'Принтер',
              inventoryNumber: '1000',
              status: 'IN_USE',
            },
          ],
        });
      if (url === '/devices/all') return Promise.resolve({ data: [] });
      if (url === '/cabinets') return Promise.resolve({ data: [] });
      return Promise.resolve({ data: [] });
    });

    render(<DevicesPage />);
    expect(await screen.findByText('Принтер')).toBeInTheDocument();
  });
});
