import React, { useEffect, useState } from 'react';
import { FaEdit, FaTrashAlt } from 'react-icons/fa';
import api from '../api';

const CabinetsPage = () => {
  const [cabinets, setCabinets] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCabinet, setEditingCabinet] = useState(null); // Храним ID редактируемого кабинета
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    capacity: 0,
  });

  const fetchCabinets = async () => {
    try {
      const response = await api.get('/cabinets');
      setCabinets(response.data);
    } catch (error) {
      console.error('Ошибка загрузки', error);
    }
  };

  useEffect(() => {
    fetchCabinets();
  }, []);

  const handleOpenCreate = () => {
    setEditingCabinet(null);
    setFormData({ name: '', description: '', capacity: 0 });
    setIsModalOpen(true);
  };

  const handleOpenEdit = (cabinet) => {
    setEditingCabinet(cabinet.id);
    setFormData({
      name: cabinet.name,
      description: cabinet.description,
      capacity: cabinet.capacity,
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCabinet) {
        // Если редактируем — PUT запрос
        await api.put(`/cabinets/${editingCabinet}`, formData);
      } else {
        // Если создаем — POST запрос
        await api.post('/cabinets', formData);
      }
      setIsModalOpen(false);
      fetchCabinets();
    } catch (error) {
      alert('Ошибка при сохранении. Возможно, такое название уже существует.');
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Удалить кабинет?')) {
      try {
        await api.delete(`/cabinets/${id}`);
        fetchCabinets();
      } catch (error) {
        alert('Нельзя удалить кабинет, если к нему привязана техника!');
      }
    }
  };

  return (
    <div className="page-container">
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          marginBottom: '20px',
        }}
      >
        <h2>Управление кабинетами</h2>
        <button className="btn" onClick={handleOpenCreate}>
          Добавить кабинет
        </button>
      </div>

      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Название</th>
              <th>Описание</th>
              <th>Вместимость</th>
              <th style={{ width: '120px' }}>Действия</th>
            </tr>
          </thead>
          <tbody>
            {cabinets.map((cab) => (
              <tr key={cab.id}>
                <td>{cab.id}</td>
                <td>{cab.name}</td>
                <td>{cab.description}</td>
                <td>{cab.capacity}</td>
                <td>
                  <FaEdit
                    className="action-icon"
                    onClick={() => handleOpenEdit(cab)}
                  />
                  <FaTrashAlt
                    className="action-icon"
                    onClick={() => handleDelete(cab.id)}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h3 style={{ textAlign: 'center', marginBottom: '20px' }}>
              {editingCabinet
                ? 'Редактирование кабинета'
                : 'Добавление кабинета'}
            </h3>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Название кабинета</label>
                <input
                  type="text"
                  required
                  value={formData.name}
                  onChange={(e) =>
                    setFormData({ ...formData, name: e.target.value })
                  }
                />
              </div>
              <div className="form-group">
                <label>Вместимость</label>
                <input
                  type="number"
                  required
                  value={formData.capacity}
                  onChange={(e) =>
                    setFormData({
                      ...formData,
                      capacity: parseInt(e.target.value),
                    })
                  }
                />
              </div>
              <div className="form-group">
                <label>Описание</label>
                <input
                  type="text"
                  value={formData.description}
                  onChange={(e) =>
                    setFormData({ ...formData, description: e.target.value })
                  }
                />
              </div>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  marginTop: '20px',
                }}
              >
                <button
                  type="button"
                  className="btn"
                  onClick={() => setIsModalOpen(false)}
                >
                  Отмена
                </button>
                <button type="submit" className="btn">
                  Подтвердить
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default CabinetsPage;
