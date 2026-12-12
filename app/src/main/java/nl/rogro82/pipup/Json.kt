package nl.rogro82.pipup

import com.fasterxml.jackson.core.JsonFactory
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule

object Json : ObjectMapper(JsonFactory()) {
    init {
        registerModule(kotlinModule())
    }
}