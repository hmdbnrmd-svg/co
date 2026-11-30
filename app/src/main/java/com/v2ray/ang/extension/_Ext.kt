package com.v2ray.ang.extension

import java.net.URI

/**
 * Some extensions
 */

val URI.idnHost: String
    get() = (host!!).replace("[", "").replace("]", "")