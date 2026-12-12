package org.codecranachan.roster.infrastrucutre

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

/**
 * Generates a new UUID v7 with the experimental Kotlin UUID API
 * as JDK 25 does not support UUID7, supported with JDK 26
 */
@OptIn(ExperimentalUuidApi::class)
fun newUUID7() = Uuid.generateV7().toJavaUuid()