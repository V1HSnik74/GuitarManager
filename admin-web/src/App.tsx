import { useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  ApiError,
  clearTokens,
  deleteCatalogItem,
  hasToken,
  loadCatalog,
  login,
  logout,
} from './api';
import type { AdminCatalogItemDto, Category, FilterTab } from './types';
import guitarMock from './assets/guitar_mock.jpeg';
import ampMock from './assets/amp_mock.jpeg';
import cabMock from './assets/cab_mock.jpeg';
import pedalMock from './assets/pedal_mock.jpeg';
import setupMock from './assets/setup_mock.jpeg';

const MOCK_IMAGES: Record<Category, string> = {
  'Гитара': guitarMock,
  'Усилитель': ampMock,
  'Кабинет': cabMock,
  'Педаль': pedalMock,
  'Пресет': setupMock,
};

const TABS: { id: FilterTab; label: string }[] = [
  { id: 'Все', label: 'Все' },
  { id: 'Гитара', label: 'Гитары' },
  { id: 'Усилитель', label: 'Усилители' },
  { id: 'Кабинет', label: 'Кабинеты' },
  { id: 'Педаль', label: 'Педали' },
  { id: 'Пресет', label: 'Пресеты' },
];

function TrashIcon({ size = 16 }: { size?: number }) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      <polyline points="3 6 5 6 21 6" />
      <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
      <path d="M10 11v6" />
      <path d="M14 11v6" />
      <path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2" />
    </svg>
  );
}

function SearchIcon() {
  return (
    <svg
      width="16"
      height="16"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      style={{ color: 'var(--outline)', flexShrink: 0 }}
    >
      <circle cx="11" cy="11" r="8" />
      <line x1="21" y1="21" x2="16.65" y2="16.65" />
    </svg>
  );
}

function ItemThumb({ item }: { item: AdminCatalogItemDto }) {
  const fallback = MOCK_IMAGES[item.category];
  return (
    <img
      className="item-thumb"
      src={item.imageUrl || fallback}
      alt={item.title}
      onError={(e) => {
        if (!e.currentTarget.dataset.fallback) {
          e.currentTarget.dataset.fallback = '1';
          e.currentTarget.src = fallback;
        }
      }}
    />
  );
}

interface LoginScreenProps {
  error: string | null;
  isLoading: boolean;
  onSubmit: (loginValue: string, password: string) => void;
}

function LoginScreen({ error, isLoading, onSubmit }: LoginScreenProps) {
  const [loginValue, setLoginValue] = useState('');
  const [password, setPassword] = useState('');

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    onSubmit(loginValue.trim(), password);
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="admin-brand">
          <span className="admin-logo">
            Guitar<span>Manager</span>
          </span>
          <span className="admin-badge">Admin</span>
        </div>
        <h1>Вход в панель</h1>
        <p>Войдите под учётной записью администратора</p>
        {error && <div className="login-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="login-field">
            <label htmlFor="login-input">Логин или email</label>
            <input
              id="login-input"
              type="text"
              placeholder="admin"
              required
              autoComplete="username"
              value={loginValue}
              onChange={(e) => setLoginValue(e.target.value)}
            />
          </div>
          <div className="login-field">
            <label htmlFor="password-input">Пароль</label>
            <input
              id="password-input"
              type="password"
              placeholder="•••••"
              required
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>
          <button className="btn-primary" type="submit" disabled={isLoading}>
            {isLoading ? 'Вход...' : 'Войти'}
          </button>
        </form>
      </div>
    </div>
  );
}

export function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(hasToken);
  const [isLoading, setIsLoading] = useState(false);
  const [items, setItems] = useState<AdminCatalogItemDto[]>([]);
  const [activeTab, setActiveTab] = useState<FilterTab>('Все');
  const [searchQuery, setSearchQuery] = useState('');
  const [loginError, setLoginError] = useState<string | null>(null);
  const [isLoggingIn, setIsLoggingIn] = useState(false);
  const [itemToDelete, setItemToDelete] = useState<AdminCatalogItemDto | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [toastError, setToastError] = useState<string | null>(null);

  const fetchData = async () => {
    setIsLoading(true);
    try {
      const data = await loadCatalog();
      setItems(data);
      setIsAuthenticated(true);
    } catch (err) {
      if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
        clearTokens();
        setIsAuthenticated(false);
        setLoginError(err.message);
      } else {
        setToastError(err instanceof Error ? err.message : 'Не удалось загрузить каталог');
      }
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (isAuthenticated) {
      void fetchData();
    }
  }, [isAuthenticated]);

  useEffect(() => {
    if (!toastError) return;
    const timer = window.setTimeout(() => setToastError(null), 4500);
    return () => window.clearTimeout(timer);
  }, [toastError]);

  const filteredItems = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return items.filter((item) => {
      if (activeTab !== 'Все' && item.category !== activeTab) return false;
      if (!q) return true;
      return (
        item.title.toLowerCase().includes(q) ||
        item.subtitle.toLowerCase().includes(q) ||
        item.ownerUsername.toLowerCase().includes(q) ||
        String(item.ownerId).includes(q)
      );
    });
  }, [items, activeTab, searchQuery]);

  const handleLogin = async (loginValue: string, password: string) => {
    setLoginError(null);
    setIsLoggingIn(true);
    try {
      await login({ login: loginValue, password });
      setIsAuthenticated(true);
    } catch (err) {
      setLoginError(err instanceof Error ? err.message : 'Ошибка входа');
    } finally {
      setIsLoggingIn(false);
    }
  };

  const handleLogout = async () => {
    await logout();
    setIsAuthenticated(false);
    setItems([]);
    setLoginError(null);
  };

  const handleConfirmDelete = async () => {
    if (!itemToDelete || isDeleting) return;
    setIsDeleting(true);
    try {
      await deleteCatalogItem(itemToDelete.category, itemToDelete.id);
      setItems((prev) =>
        prev.filter((i) => !(i.id === itemToDelete.id && i.category === itemToDelete.category))
      );
      setItemToDelete(null);
    } catch (err) {
      setItemToDelete(null);
      setToastError(err instanceof Error ? err.message : 'Не удалось удалить запись');
    } finally {
      setIsDeleting(false);
    }
  };

  if (!isAuthenticated) {
    return (
      <LoginScreen
        error={loginError}
        isLoading={isLoggingIn}
        onSubmit={(l, p) => void handleLogin(l, p)}
      />
    );
  }

  return (
    <div className="admin-page">
      <header className="admin-header">
        <div className="admin-header__inner">
          <div className="admin-brand">
            <span className="admin-logo">
              Guitar<span>Manager</span>
            </span>
            <span className="admin-badge">Admin</span>
          </div>
          <div className="admin-header__actions">
            <span className="admin-total">Всего записей: {items.length}</span>
            <button className="btn-ghost" onClick={() => void fetchData()}>
              Обновить
            </button>
            <button className="btn-ghost" onClick={() => void handleLogout()}>
              Выйти
            </button>
          </div>
        </div>
      </header>

      <main className="admin-main">
        <div className="admin-heading">
          <div>
            <h1>Каталог оборудования</h1>
            <p>Просмотр всех гитар, усилителей, кабинетов, педалей и пресетов пользователей</p>
          </div>
          <div className="admin-count-pill">
            Показано {filteredItems.length} из {items.length}
          </div>
        </div>

        <div className="admin-toolbar">
          <div className="admin-tabs" role="tablist">
            {TABS.map((tab) => (
              <button
                key={tab.id}
                role="tab"
                aria-selected={activeTab === tab.id}
                className="admin-tab"
                onClick={() => setActiveTab(tab.id)}
              >
                {tab.label}
              </button>
            ))}
          </div>

          <div className="admin-search">
            <SearchIcon />
            <input
              type="text"
              placeholder="Поиск по названию, характеристикам, владельцу..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
            />
          </div>
        </div>

        <div className="admin-table-card">
          {isLoading ? (
            <div className="admin-empty">
              <h2>Загрузка каталога...</h2>
              <p>Получаем оборудование и пресеты пользователей</p>
            </div>
          ) : filteredItems.length === 0 ? (
            <div className="admin-empty">
              <h2>Ничего не найдено</h2>
              <p>Попробуйте изменить категорию или поисковый запрос</p>
            </div>
          ) : (
            <div className="admin-table-scroll">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Оборудование</th>
                    <th>Категория</th>
                    <th>Владелец</th>
                    <th>ID владельца</th>
                    <th>Действия</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredItems.map((item) => (
                    <tr key={`${item.category}-${item.id}`}>
                      <td>
                        <div className="item-cell">
                          <ItemThumb item={item} />
                          <div className="item-meta">
                            <span className="item-title">{item.title}</span>
                            <span className="item-specs">{item.subtitle}</span>
                          </div>
                        </div>
                      </td>
                      <td>
                        <span className="category-pill">{item.category}</span>
                      </td>
                      <td>
                        <span className="username-text">{item.ownerUsername}</span>
                      </td>
                      <td>
                        <span className="user-id-text">#{item.ownerId}</span>
                      </td>
                      <td>
                        <button className="btn-delete" onClick={() => setItemToDelete(item)}>
                          <TrashIcon size={14} />
                          Удалить
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>

      {itemToDelete && (
        <div className="delete-modal">
          <div
            className="delete-modal__backdrop"
            onClick={() => {
              if (!isDeleting) setItemToDelete(null);
            }}
          />
          <div className="delete-modal__dialog">
            <div className="delete-modal__icon">
              <TrashIcon size={22} />
            </div>
            <div className="delete-modal__header">
              <h2>Удалить запись?</h2>
              <p>Это действие нельзя отменить.</p>
            </div>
            <div className="delete-modal__preview">
              <ItemThumb item={itemToDelete} />
              <div className="item-meta">
                <span className="item-title">{itemToDelete.title}</span>
                <span className="item-specs">
                  {itemToDelete.category} · {itemToDelete.ownerUsername} (#{itemToDelete.ownerId})
                </span>
              </div>
            </div>
            <div className="delete-modal__actions">
              <button
                className="btn-cancel"
                disabled={isDeleting}
                onClick={() => setItemToDelete(null)}
              >
                Отмена
              </button>
              <button
                className="btn-confirm-delete"
                disabled={isDeleting}
                onClick={() => void handleConfirmDelete()}
              >
                {isDeleting ? 'Удаление...' : 'Удалить'}
              </button>
            </div>
          </div>
        </div>
      )}

      {toastError && (
        <div className="admin-toast">
          <span>{toastError}</span>
          <button onClick={() => setToastError(null)} aria-label="Закрыть">
            &times;
          </button>
        </div>
      )}
    </div>
  );
}