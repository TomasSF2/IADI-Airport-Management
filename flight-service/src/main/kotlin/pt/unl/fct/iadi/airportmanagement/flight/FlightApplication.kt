package pt.unl.fct.iadi.airportmanagement.flight

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients

@EnableFeignClients
@SpringBootApplication
class FlightApplication

fun main(args: Array<String>) {
    runApplication<FlightApplication>(*args)
}
