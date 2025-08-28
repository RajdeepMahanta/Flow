package com.rajdeep.flow.data.remote.dto

import com.google.firebase.firestore.PropertyName
import java.util.Date // Added import

data class ServerDto(
    @get:PropertyName("server_id") @set:PropertyName("server_id") var serverId: String = "",
    var name: String = "",
    @get:PropertyName("icon_url") @set:PropertyName("icon_url") var iconUrl: String? = null,
    @get:PropertyName("owner_id") @set:PropertyName("owner_id") var ownerId: String = "",
    @get:PropertyName("member_count") @set:PropertyName("member_count") var memberCount: Int = 0,
    // Timestamps are good practice for Firestore documents
    @get:PropertyName("created_at") @set:PropertyName("created_at") var createdAt: Date? = null, // Changed to Date?
    @get:PropertyName("updated_at") @set:PropertyName("updated_at") var updatedAt: Date? = null,  // Changed to Date?
    @get:PropertyName("channels") @set:PropertyName("channels") var channels: List<String>? = emptyList() // Added channels
) {
    // Firestore requires a no-argument constructor for deserialization
    constructor() : this("", "", null, "", 0, null, null, emptyList()) // Adjusted no-arg constructor
}
