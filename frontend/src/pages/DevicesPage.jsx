import { useEffect, useState } from 'react';
import {
  FaEdit,
  FaTrashAlt,
  FaChevronDown,
  FaChevronRight,
} from 'react-icons/fa';
import api from '../api';

const DevicesPage = () => {
  const [devices, setDevices] = useState([]);
  const [allDevices, setAllDevices] = useState([]);
  const [cabinets, setCabinets] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingDevice, setEditingDevice] = useState(null);

  const [searchTerm, setSearchTerm] = useState('');
  const [filterCabinet, setFilterCabinet] = useState('');
  const [expandedRows, setExpandedRows] = useState([]);

  const [formData, setFormData] = useState({
    name: '',
    status: 'IN_USE',
    cabinetId: null,
    parentId: null,
  });

  const fetchData = async () => {
    try {
      const devicesRes = await api.get('/devices');
      setDevices(devicesRes.data);

      const rootIdsWithChildren = devicesRes.data
        .filter((d) => d.children && d.children.length > 0)
        .map((d) => d.id);
      setExpandedRows(rootIdsWithChildren);

      const allDevicesRes = await api.get('/devices/all');
      setAllDevices(allDevicesRes.data);

      const cabinetsRes = await api.get('/cabinets');
      setCabinets(cabinetsRes.data);
    } catch (error) {
      console.error('Ошибка загрузки данных', error);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const toggleRow = (id) => {
    setExpandedRows((prev) =>
      prev.includes(id) ? prev.filter((rowId) => rowId !== id) : [...prev, id],
    );
  };

  const handleOpenCreate = () => {
    setEditingDevice(null);
    setFormData({
      name: '',
      status: 'IN_USE',
      cabinetId: null,
      parentId: null,
    });
    setIsModalOpen(true);
  };

  const handleOpenEdit = (device) => {
    setEditingDevice(device.id);
    setFormData({
      name: device.name,
      status: device.status,
      cabinetId: device.cabinetId || null,
      parentId: device.parentId || null,
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingDevice) {
        await api.put(`/devices/${editingDevice}`, formData);
      } else {
        await api.post('/devices', formData);
      }
      setIsModalOpen(false);
      fetchData();
    } catch (error) {
      const errorMessage =
        error.response?.data?.message || 'Ошибка при сохранении техники';
      alert(errorMessage);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Удалить технику?')) {
      try {
        await api.delete(`/devices/${id}`);
        fetchData();
      } catch {
        alert(
          'Нельзя удалить устройство, пока к нему привязана другая техника!',
        );
      }
    }
  };

  const filterDevices = (deviceList) => {
    return deviceList
      .map((dev) => {
        const matchesSearch =
          dev.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
          dev.inventoryNumber.includes(searchTerm);
        const matchesCabinet = filterCabinet
          ? dev.cabinetId === parseInt(filterCabinet)
          : true;

        let filteredChildren = [];
        if (dev.children) {
          filteredChildren = filterDevices(dev.children);
        }

        if (matchesSearch && matchesCabinet) {
          return { ...dev, children: filteredChildren };
        } else if (filteredChildren.length > 0) {
          return { ...dev, children: filteredChildren };
        }
        return null;
      })
      .filter((dev) => dev !== null);
  };

  const visibleDevices = filterDevices(devices);

  const renderRows = (deviceList, depth = 0) => {
    return deviceList.flatMap((dev) => {
      const isExpanded = expandedRows.includes(dev.id);
      const hasChildren = dev.children && dev.children.length > 0;
      const rowClass = depth > 0 ? 'child-row' : '';

      const indentStyle = depth > 0 ? { paddingLeft: `${depth * 25}px` } : {};

      const row = (
        <tr key={dev.id} className={rowClass}>
          <td style={indentStyle}>
            <span
              className="toggle-icon"
              onClick={() => hasChildren && toggleRow(dev.id)}
            >
              {hasChildren ? (
                isExpanded ? (
                  <FaChevronDown size={12} />
                ) : (
                  <FaChevronRight size={12} />
                )
              ) : null}
            </span>
            {dev.inventoryNumber}
          </td>
          <td>{dev.name}</td>
          <td>{dev.cabinetName || 'Не указан'}</td>
          <td>{dev.status === 'IN_USE' ? 'В работе' : 'Неисправен'}</td>
          <td>
            <FaEdit
              className="action-icon"
              title="Изменить"
              onClick={() => handleOpenEdit(dev)}
            />
            <FaTrashAlt
              className="action-icon"
              title="Удалить"
              onClick={() => handleDelete(dev.id)}
            />
          </td>
        </tr>
      );

      if (hasChildren && isExpanded) {
        return [row, ...renderRows(dev.children, depth + 1)];
      }
      return [row];
    });
  };

  const availableParents = allDevices.filter((d) => {
    if (d.id === editingDevice) return false;
    if (!formData.cabinetId) return false;
    return d.cabinetId === formData.cabinetId && !d.parentId;
  });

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
        <h2>Управление техникой</h2>
        <button className="btn" onClick={handleOpenCreate}>
          Добавить технику
        </button>
      </div>

      <div style={{ display: 'flex', gap: '10px', marginBottom: '15px' }}>
        <input
          type="text"
          placeholder="Поиск: Введите название или инвентарный номер..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          style={{
            flex: 1,
            padding: '10px',
            borderRadius: '4px',
            border: '1px solid #000',
          }}
        />
        <select
          value={filterCabinet}
          onChange={(e) => setFilterCabinet(e.target.value)}
          style={{
            padding: '10px',
            borderRadius: '4px',
            border: '1px solid #000',
          }}
        >
          <option value="">Фильтр: Все кабинеты</option>
          {cabinets.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </div>

      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>Инв. номер</th>
              <th>Название</th>
              <th>Кабинет</th>
              <th>Статус</th>
              <th style={{ width: '120px' }}>Действия</th>
            </tr>
          </thead>
          <tbody>{renderRows(visibleDevices)}</tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className="modal-overlay">
          <div className="modal-content">
            <h3 style={{ textAlign: 'center', marginBottom: '20px' }}>
              {editingDevice ? 'Редактирование техники' : 'Добавление техники'}
            </h3>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="dev-name">Название техники</label>
                <input
                  id="dev-name"
                  type="text"
                  required
                  value={formData.name}
                  onChange={(e) =>
                    setFormData({ ...formData, name: e.target.value })
                  }
                />
              </div>

              <div className="form-group">
                <label htmlFor="dev-cabinet">Кабинет</label>
                <select
                  id="dev-cabinet"
                  required
                  value={formData.cabinetId || ''}
                  onChange={(e) => {
                    const newCabinetId = e.target.value
                      ? parseInt(e.target.value)
                      : null;
                    setFormData({
                      ...formData,
                      cabinetId: newCabinetId,
                      parentId: null,
                    });
                  }}
                >
                  <option value="">Выберите кабинет</option>
                  {cabinets.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name}
                    </option>
                  ))}
                </select>
              </div>

              {editingDevice && (
                <div className="form-group">
                  <label htmlFor="dev-status">Статус</label>
                  <select
                    id="dev-status"
                    value={formData.status}
                    onChange={(e) =>
                      setFormData({ ...formData, status: e.target.value })
                    }
                  >
                    <option value="IN_USE">В работе</option>
                    <option value="FAULTY">Неисправен</option>
                  </select>
                </div>
              )}

              <div className="form-group">
                <label htmlFor="dev-parent">Родительский элемент</label>
                <select
                  id="dev-parent"
                  value={formData.parentId || ''}
                  onChange={(e) => {
                    const selectedValue = e.target.value;
                    setFormData({
                      ...formData,
                      parentId: selectedValue
                        ? parseInt(selectedValue, 10)
                        : null,
                    });
                  }}
                  disabled={!formData.cabinetId}
                >
                  <option value="">Нет (Корневое устройство)</option>
                  {availableParents.map((d) => (
                    <option key={d.id} value={d.id}>
                      {d.name} ({d.inventoryNumber})
                    </option>
                  ))}
                </select>
                {!formData.cabinetId && (
                  <small style={{ color: 'red' }}>
                    Сначала выберите кабинет
                  </small>
                )}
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

export default DevicesPage;
