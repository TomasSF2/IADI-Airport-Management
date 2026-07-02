package pt.unl.fct.iadi.airportmanagement.baggage.controller

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.BaggageClaimDTO
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.BaggageItemDTO
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.OpenBaggageClaimRequest
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.RegisterBaggageItemRequest
import pt.unl.fct.iadi.airportmanagement.baggage.model.ItemStatus
import pt.unl.fct.iadi.airportmanagement.baggage.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.baggage.security.JwtService
import pt.unl.fct.iadi.airportmanagement.baggage.service.BaggageService
import java.time.LocalDateTime
import java.util.*

@WebMvcTest(BaggageController::class)
class TestBaggageController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockitoBean
    private lateinit var baggageService: BaggageService

    @MockitoBean
    private lateinit var jwtService: JwtService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @BeforeEach
    fun setup() {
        whenever(jwtFilter.doFilter(
            any(), any(), any())
        ).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(args[0] as ServletRequest, args[1] as ServletResponse)
        }
    }

    @Test
    @WithMockUser(roles = ["BAGGAGE_HANDLER"])
    fun `GET getClaims should return list of claims`() {
        val claim = BaggageClaimDTO(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            false,
            LocalDateTime.now()
        )
        whenever(baggageService.getClaims(
            anyOrNull(),
            anyOrNull(),
            anyOrNull())
        ).thenReturn(listOf(claim))

        mockMvc.perform(get("/baggages/claims"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
    }

    @Test
    @WithMockUser(roles = ["BAGGAGE_HANDLER"])
    fun `GET getClaimById should return claim`() {
        val id = UUID.randomUUID()
        val claim = BaggageClaimDTO(
            id,
            UUID.randomUUID(),
            UUID.randomUUID(), UUID.randomUUID(), false, LocalDateTime.now())
        whenever(baggageService.getClaimById(id)).thenReturn(claim)

        mockMvc.perform(get("/baggages/claims/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id.toString()))
    }

    @Test
    @WithMockUser(roles = ["PASSENGER"])
    fun `POST openClaim should return created claim`() {
        val request = OpenBaggageClaimRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID()
        )
        val claim = BaggageClaimDTO(
            UUID.randomUUID(),
            request.passengerId,
            request.bookingId,
            request.flightId,
            false,
            LocalDateTime.now()
        )
        whenever(baggageService.openClaim(any())).thenReturn(claim)

        mockMvc.perform(post("/baggages/claims")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.passengerId").value(request.passengerId.toString()))
    }

    @Test
    @WithMockUser(roles = ["PASSENGER"])
    fun `POST registerItem should return created item`() {
        val claimId = UUID.randomUUID()
        val request = RegisterBaggageItemRequest("TAG123")
        val item = BaggageItemDTO(UUID.randomUUID(), claimId, "TAG123", ItemStatus.REGISTERED)
        
        whenever(baggageService.registerItem(any(), any())).thenReturn(item)

        mockMvc.perform(post("/baggages/claims/$claimId/items")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.tagNumber").value("TAG123"))
    }

    @Test
    @WithMockUser(roles = ["BAGGAGE_HANDLER"])
    fun `GET getItemsForClaim should return list of items`() {
        val claimId = UUID.randomUUID()
        val item = BaggageItemDTO(UUID.randomUUID(), claimId, "TAG123", ItemStatus.REGISTERED)
        whenever(baggageService.getItemsForClaim(claimId)).thenReturn(listOf(item))

        mockMvc.perform(get("/baggages/claims/$claimId/items"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
    }

    @Test
    @WithMockUser(roles = ["BAGGAGE_HANDLER"])
    fun `PATCH issueReceipt should return claim`() {
        val claimId = UUID.randomUUID()
        val claim = BaggageClaimDTO(claimId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), true, LocalDateTime.now())
        whenever(baggageService.issueReceipt(claimId)).thenReturn(claim)

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/baggages/claims/$claimId/receipt")
            .with(csrf()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.receiptIssued").value(true))
    }

    @Test
    @WithMockUser(roles = ["BAGGAGE_HANDLER"])
    fun `PATCH updateItemStatus should return item`() {
        val itemId = UUID.randomUUID()
        val request = pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.UpdateBaggageItemStatusRequest(ItemStatus.DROPPED)
        val item = BaggageItemDTO(itemId, UUID.randomUUID(), "TAG123", ItemStatus.DROPPED)
        
        whenever(baggageService.updateItemStatus(eq(itemId), any())).thenReturn(item)

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/baggages/items/$itemId/status")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("DROPPED"))
    }
}
