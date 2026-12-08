package org.codecranachan.roster.test

import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.ResultActionsDsl

fun ResultActionsDsl.andExpectIsOk() = andExpect { status { isOk() } }
fun ResultActionsDsl.andExpectIsUnauthorized() = andExpect { status { isUnauthorized() } }
fun ResultActionsDsl.andExpectIsForbidden() = andExpect { status { isForbidden() } }

fun ResultActionsDsl.andExpectJson(json: String) = andExpect { content { json(json, JsonCompareMode.STRICT) } }
