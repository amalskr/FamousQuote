package com.flatrocktech.famousquote.data.local.quote

class InMemoryQuoteSyncStorage(private var synced: Boolean = false) : QuoteSyncStorage {

    override suspend fun isSynced(): Boolean = synced

    override suspend fun setSynced(synced: Boolean) {
        this.synced = synced
    }
}
