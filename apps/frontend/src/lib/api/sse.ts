import { appConfig } from '$config/app';

type SseEventHandler = (event: { type: string; data: unknown }) => void;

export class NotificationSseClient {
	private eventSource: EventSource | null = null;
	private listeners: Set<SseEventHandler> = new Set();
	private reconnectTimeout: ReturnType<typeof setTimeout> | null = null;
	private shouldReconnect = true;
	private maxReconnectAttempts = 10;
	private reconnectAttempts = 0;

	connect() {
		if (this.eventSource?.readyState === EventSource.OPEN) return;

		this.shouldReconnect = true;
		const url = `${appConfig.apiBaseUrl}/notifications/stream`;
		this.eventSource = new EventSource(url, { withCredentials: true });

		this.eventSource.addEventListener('notification', (event) => {
			try {
				const parsed = JSON.parse(event.data);
				this.reconnectAttempts = 0;
				this.notifyListeners({ type: 'notification', data: parsed });
			} catch {
			}
		});

		this.eventSource.addEventListener('unread_count', (event) => {
			try {
				const parsed = JSON.parse(event.data);
				this.reconnectAttempts = 0;
				this.notifyListeners({ type: 'unread_count', data: parsed });
			} catch {
			}
		});

		this.eventSource.addEventListener('heartbeat', () => {
			this.reconnectAttempts = 0;
			this.notifyListeners({ type: 'heartbeat', data: null });
		});

		this.eventSource.onerror = () => {
			this.close();
			if (this.shouldReconnect && this.reconnectAttempts < this.maxReconnectAttempts) {
				this.reconnectAttempts++;
				const delay = Math.min(1000 * 2 ** this.reconnectAttempts, 30000);
				this.reconnectTimeout = setTimeout(() => this.connect(), delay);
			}
		};
	}

	close() {
		if (this.reconnectTimeout) {
			clearTimeout(this.reconnectTimeout);
			this.reconnectTimeout = null;
		}
		if (this.eventSource) {
			this.eventSource.close();
			this.eventSource = null;
		}
	}

	disconnect() {
		this.shouldReconnect = false;
		this.reconnectAttempts = 0;
		this.close();
	}

	subscribe(handler: SseEventHandler): () => void {
		this.listeners.add(handler);
		return () => {
			this.listeners.delete(handler);
		};
	}

	private notifyListeners(event: { type: string; data: unknown }) {
		for (const handler of this.listeners) {
			try {
				handler(event);
			} catch {
			}
		}
	}
}

export const notificationSseClient = new NotificationSseClient();
