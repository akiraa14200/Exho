import {
  DATABASE_NAME,
  DATABASE_VERSION,
  STORE_NAMES,
} from "./schema";

let databasePromise: Promise<IDBDatabase> | undefined;

function openDatabase(): Promise<IDBDatabase> {
  if (typeof indexedDB === "undefined") {
    return Promise.reject(new Error("This browser does not support IndexedDB."));
  }

  if (databasePromise) return databasePromise;

  databasePromise = new Promise((resolve, reject) => {
    const request = indexedDB.open(DATABASE_NAME, DATABASE_VERSION);

    request.onupgradeneeded = () => {
      const db = request.result;

      if (!db.objectStoreNames.contains(STORE_NAMES.tracks)) {
        db.createObjectStore(STORE_NAMES.tracks, { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains(STORE_NAMES.playlists)) {
        db.createObjectStore(STORE_NAMES.playlists, { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains(STORE_NAMES.liked)) {
        db.createObjectStore(STORE_NAMES.liked, { keyPath: "id" });
      }
      if (!db.objectStoreNames.contains(STORE_NAMES.history)) {
        const history = db.createObjectStore(STORE_NAMES.history, { keyPath: "trackId" });
        history.createIndex("playedAt", "playedAt", { unique: false });
      }
      if (!db.objectStoreNames.contains(STORE_NAMES.settings)) {
        db.createObjectStore(STORE_NAMES.settings, { keyPath: "key" });
      }
    };

    request.onsuccess = () => {
      const db = request.result;
      db.onversionchange = () => {
        db.close();
        databasePromise = undefined;
      };
      resolve(db);
    };

    request.onerror = () => {
      databasePromise = undefined;
      reject(request.error ?? new Error("Could not open EXHO storage."));
    };

    request.onblocked = () => {
      reject(new Error("EXHO storage upgrade is blocked by another open tab."));
    };
  });

  return databasePromise;
}

export async function withStore<T>(
  storeName: string,
  mode: IDBTransactionMode,
  action: (store: IDBObjectStore) => IDBRequest<T>,
): Promise<T> {
  const db = await openDatabase();

  return new Promise((resolve, reject) => {
    const transaction = db.transaction(storeName, mode);
    const request = action(transaction.objectStore(storeName));

    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error ?? new Error("EXHO storage request failed."));
    transaction.onabort = () => reject(transaction.error ?? new Error("EXHO storage transaction aborted."));
  });
}

export async function withStores<T>(
  storeNames: string[],
  mode: IDBTransactionMode,
  action: (stores: Record<string, IDBObjectStore>) => IDBRequest<any>,
): Promise<T> {
  const db = await openDatabase();

  return new Promise((resolve, reject) => {
    const transaction = db.transaction(storeNames, mode);
    const stores = Object.fromEntries(storeNames.map((name) => [name, transaction.objectStore(name)]));
    const request = action(stores);

    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error ?? new Error("EXHO storage request failed."));
    transaction.onabort = () => reject(transaction.error ?? new Error("EXHO storage transaction aborted."));
  });
}
