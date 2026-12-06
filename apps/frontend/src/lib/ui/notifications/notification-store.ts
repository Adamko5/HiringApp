import { getUnreadCount } from '$api/notifications';
import { notificationSseClient } from '$api/sse';

type Listener = (state: { unreadCount: number }) => void;

class NotificationsStore {
	private _unreadCount = 0;
	private listeners = new Set<Listener>();
	private unsubSse: (() => void) | null = null;
	private pollTimer: ReturnType<typeof setInterval> | null = null;

	get unreadCount() {
		return this._unreadCount;
	}

	async init() {
		await this.refreshUnreadCount();

		notificationSseClient.connect();
		this.unsubSse = notificationSseClient.subscribe((event: { type: string; data: unknown }) => {
			if (event.type === 'unread_count') {
				const data = event.data as { count: number };
				this._unreadCount = data.count;
				this.notifyListeners();
			} else if (event.type === 'notification') {
				void this.refreshUnreadCount();
			}
		});

		this.pollTimer ??= setInterval(() => {
			void this.refreshUnreadCount();
		}, 60_000);
	}

	private async refreshUnreadCount() {
		try {
			this._unreadCount = await getUnreadCount();
			this.notifyListeners();
		} catch {
		}
	}

	destroy() {
		this.unsubSse?.();
		notificationSseClient.disconnect();
		if (this.pollTimer) {
			clearInterval(this.pollTimer);
			this.pollTimer = null;
		}
		this.listeners.clear();
	}

	listen(callback: Listener): () => void {
		this.listeners.add(callback);
		return () => {
			this.listeners.delete(callback);
		};
	}

	private notifyListeners() {
		const state = { unreadCount: this._unreadCount };
		for (const listener of this.listeners) {
			listener(state);
		}
	}
}

export const notificationsStore = new NotificationsStore();
