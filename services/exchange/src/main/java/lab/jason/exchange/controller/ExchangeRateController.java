package lab.jason.exchange.controller;

import lab.jason.exchange.domain.ExchangeRate;
import lab.jason.exchange.repository.ExchangeRateRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rates")
@Tag(name = "실시간 환율 대시보드", description = "스케줄링으로 수집된 최신 환율 정보를 제공")
public class ExchangeRateController {

  private final ExchangeRateRepository exchangeRateRepository;

  public ExchangeRateController(ExchangeRateRepository exchangeRateRepository) {
    this.exchangeRateRepository = exchangeRateRepository;
  }

  /**
   * DB에 저장된 모든 환율 정보 중 최신 정보들을 조회합니다.
   * (여기서는 DB에 있는 모든 데이터를 반환하는 것으로 가정합니다. 실제로는 최신 날짜로 필터링해야 합니다.)
   */
  @GetMapping("/all")
  public ResponseEntity<List<ExchangeRate>> getAllRates() {
    List<ExchangeRate> rates = exchangeRateRepository.findAll();
    return ResponseEntity.ok(rates);
  }

  // 💡 심화: 특정 통화의 최신 환율만 조회하는 API 추가 가능
}
