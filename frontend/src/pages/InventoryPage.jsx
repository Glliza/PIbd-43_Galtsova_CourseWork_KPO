import { useEffect, useState } from 'react';
import {
  FaPlus,
  FaChevronDown,
  FaChevronRight,
  FaFileAlt,
} from 'react-icons/fa';
import api from '../api';

const InventoryPage = () => {
  const [history, setHistory] = useState([]);
  const [activeInventory, setActiveInventory] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [expandedRows, setExpandedRows] = useState([]);

  // Состояния для отчета
  const [reportModalOpen, setReportModalOpen] = useState(false);
  const [selectedReport, setSelectedReport] = useState(null);
  const [reportExpanded, setReportExpanded] = useState([]);

  const fetchData = async () => {
    setIsLoading(true);
    try {
      try {
        const activeRes = await api.get('/inventories/active');
        setActiveInventory(activeRes.data);
        const rootIds = activeRes.data.items
          .filter((i) => i.children && i.children.length > 0)
          .map((i) => i.itemId);
        setExpandedRows(rootIds);
      } catch {
        setActiveInventory(null);
      }
      const historyRes = await api.get('/inventories/history');
      setHistory(historyRes.data);
    } catch (error) {
      console.error('Ошибка загрузки', error);
    } finally {
      setIsLoading(false);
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

  const toggleReportRow = (id) => {
    setReportExpanded((prev) =>
      prev.includes(id) ? prev.filter((rowId) => rowId !== id) : [...prev, id],
    );
  };

  const handleStartInventory = async () => {
    try {
      const res = await api.post('/inventories/start');
      setActiveInventory(res.data);
      const rootIds = res.data.items
        .filter((i) => i.children && i.children.length > 0)
        .map((i) => i.itemId);
      setExpandedRows(rootIds);
    } catch (error) {
      console.error(error);
    }
  };

  const handleToggleItem = async (itemId, currentStatus) => {
    try {
      await api.put(`/inventories/items/${itemId}?isChecked=${!currentStatus}`);
      const activeRes = await api.get('/inventories/active');
      setActiveInventory(activeRes.data);
    } catch (error) {
      console.error(error);
    }
  };

  const handleCompleteInventory = async () => {
    if (window.confirm('Завершить инвентаризацию?')) {
      try {
        await api.post(`/inventories/${activeInventory.id}/complete`);
        setActiveInventory(null);
        fetchData();
      } catch (error) {
        console.error(error);
      }
    }
  };

  // Открытие отчета
  const handleOpenReport = (inv) => {
    setSelectedReport(inv);
    // Раскрываем все узлы в отчете по умолчанию
    const rootIds = inv.items
      .filter((i) => i.children && i.children.length > 0)
      .map((i) => i.itemId);
    setReportExpanded(rootIds);
    setReportModalOpen(true);
  };

  const countAllItems = (items) => {
    let total = 0;
    let checked = 0;
    for (const item of items) {
      total += 1;
      if (item.checked) checked += 1;
      if (item.children && item.children.length > 0) {
        const childCounts = countAllItems(item.children);
        total += childCounts.total;
        checked += childCounts.checked;
      }
    }
    return { total, checked };
  };

  const { total: totalItems, checked: checkedItems } = activeInventory
    ? countAllItems(activeInventory.items)
    : { total: 0, checked: 0 };

  const progressPercent =
    totalItems === 0 ? 0 : Math.round((checkedItems / totalItems) * 100);

  if (isLoading)
    return (
      <div className="page-container">
        <h2>Загрузка...</h2>
      </div>
    );

  // Рендер строк (для активной и для отчета)
  const renderRows = (items, depth = 0, isReport = false) => {
    const currentExpanded = isReport ? reportExpanded : expandedRows;
    const toggleFn = isReport ? toggleReportRow : toggleRow;

    return items.flatMap((item) => {
      const isExpanded = currentExpanded.includes(item.itemId);
      const hasChildren = item.children && item.children.length > 0;
      const indentStyle = depth > 0 ? { paddingLeft: `${depth * 25}px` } : {};

      const row = (
        <tr key={item.itemId} className={depth > 0 ? 'child-row' : ''}>
          <td style={indentStyle}>
            <span
              className="toggle-icon"
              onClick={() => hasChildren && toggleFn(item.itemId)}
            >
              {hasChildren ? (
                isExpanded ? (
                  <FaChevronDown size={12} />
                ) : (
                  <FaChevronRight size={12} />
                )
              ) : null}
            </span>
            {item.inventoryNumber}
          </td>
          <td>{item.deviceName}</td>
          <td style={{ textAlign: 'center' }}>
            {isReport ? (
              <span>{item.checked ? 'Присутствует' : 'Отсутствует'}</span>
            ) : (
              <input
                type="checkbox"
                checked={item.checked}
                onChange={() => handleToggleItem(item.itemId, item.checked)}
                style={{ width: '20px', height: '20px', cursor: 'pointer' }}
              />
            )}
          </td>
        </tr>
      );

      if (hasChildren && isExpanded) {
        return [row, ...renderRows(item.children, depth + 1, isReport)];
      }
      return [row];
    });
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
        <h2>Инвентаризация</h2>
        {!activeInventory && (
          <button
            className="btn"
            onClick={handleStartInventory}
            style={{ display: 'flex', alignItems: 'center', gap: '8px' }}
          >
            <FaPlus /> Провести новую инвентаризацию
          </button>
        )}
      </div>

      {activeInventory ? (
        <div>
          <div
            style={{
              padding: '20px',
              border: '1px solid #000',
              borderRadius: '8px',
              marginBottom: '20px',
            }}
          >
            <div
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                marginBottom: '10px',
              }}
            >
              <strong>
                Прогресс: {checkedItems} из {totalItems} проверено
              </strong>
              <strong>{progressPercent}%</strong>
            </div>
            <div
              style={{
                width: '100%',
                height: '10px',
                backgroundColor: '#c0c0c0',
                borderRadius: '5px',
                overflow: 'hidden',
              }}
            >
              <div
                style={{
                  width: `${progressPercent}%`,
                  height: '100%',
                  backgroundColor: '#4caf50',
                  transition: 'width 0.3s',
                }}
              ></div>
            </div>
          </div>

          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Инв. номер</th>
                  <th>Техника</th>
                  <th style={{ textAlign: 'center' }}>Проверка</th>
                </tr>
              </thead>
              <tbody>{renderRows(activeInventory.items)}</tbody>
            </table>
          </div>

          <div
            style={{
              marginTop: '20px',
              display: 'flex',
              justifyContent: 'flex-end',
            }}
          >
            <button className="btn" onClick={handleCompleteInventory}>
              Завершить инвентаризацию
            </button>
          </div>
        </div>
      ) : (
        <div>
          <h3 style={{ marginBottom: '15px' }}>История инвентаризаций</h3>
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>№</th>
                  <th>Дата завершения</th>
                  <th>Проверено единиц</th>
                  <th>Расхождения</th>
                  <th style={{ width: '80px', textAlign: 'center' }}>
                    Действия
                  </th>
                </tr>
              </thead>
              <tbody>
                {history.length === 0 ? (
                  <tr>
                    <td
                      colSpan="5"
                      style={{ textAlign: 'center', padding: '20px' }}
                    >
                      История пуста
                    </td>
                  </tr>
                ) : (
                  history.map((inv, index) => {
                    // Считаем ненайденные элементы
                    const missingItems = inv.items.filter((i) => !i.checked);

                    return (
                      <tr key={inv.id}>
                        <td>{index + 1}</td>
                        <td>{new Date(inv.endDate).toLocaleString()}</td>
                        <td>{countAllItems(inv.items).total}</td>
                        <td>
                          {missingItems.length === 0 ? (
                            <span>Расхождений нет</span>
                          ) : (
                            <div style={{ fontSize: '14px' }}>
                              {missingItems.map((m) => (
                                <div key={m.itemId}>
                                  - {m.deviceName} (инв. № {m.inventoryNumber})
                                </div>
                              ))}
                            </div>
                          )}
                        </td>
                        <td style={{ textAlign: 'center' }}>
                          <FaFileAlt
                            className="action-icon"
                            title="Просмотреть детальный отчет"
                            onClick={() => handleOpenReport(inv)}
                            style={{ margin: 0 }}
                          />
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* МОДАЛЬНОЕ ОКНО ОТЧЕТА */}
      {reportModalOpen && selectedReport && (
        <div className="modal-overlay">
          <div
            className="modal-content"
            style={{ width: '800px', maxHeight: '90vh', overflowY: 'auto' }}
          >
            <h3 style={{ textAlign: 'center', marginBottom: '20px' }}>
              Детальный отчет по инвентаризации от{' '}
              {new Date(selectedReport.endDate).toLocaleString()}
            </h3>

            {/* Сводка */}
            {(() => {
              const { total, checked } = countAllItems(selectedReport.items);
              const missing = total - checked;
              return (
                <div
                  style={{
                    display: 'flex',
                    justifyContent: 'space-around',
                    marginBottom: '20px',
                    padding: '15px',
                    backgroundColor: '#D9D9D9',
                    borderRadius: '8px',
                    border: '1px solid #000',
                  }}
                >
                  <div>
                    <strong>Всего единиц:</strong> {total}
                  </div>
                  <div>
                    <strong>Присутствует:</strong> {checked}
                  </div>
                  <div>
                    <strong>Отсутствует:</strong> {missing}
                  </div>
                </div>
              );
            })()}

            {/* Дерево техники */}
            <div className="table-wrapper" style={{ marginTop: 0 }}>
              <table>
                <thead>
                  <tr>
                    <th>Инв. номер</th>
                    <th>Техника</th>
                    <th style={{ textAlign: 'center' }}>Статус</th>
                  </tr>
                </thead>
                <tbody>{renderRows(selectedReport.items, 0, true)}</tbody>
              </table>
            </div>

            <div
              style={{
                display: 'flex',
                justifyContent: 'flex-end',
                marginTop: '20px',
              }}
            >
              <button className="btn" onClick={() => setReportModalOpen(false)}>
                Закрыть
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default InventoryPage;
