package lab.jason.exchange.service;

import lab.jason.exchange.client.EximApiClient;
import lab.jason.exchange.domain.ExchangeRate;
import lab.jason.exchange.repository.ExchangeRateRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ExchangeRateScheduler {

  private final EximApiClient eximApiClient;
  private final ExchangeRateRepository exchangeRateRepository;

  public ExchangeRateScheduler(EximApiClient eximApiClient, ExchangeRateRepository exchangeRateRepository) {
    this.eximApiClient = eximApiClient;
    this.exchangeRateRepository = exchangeRateRepository;
  }

  /**
   * 💡 매일 새벽 3시에 환율 정보를 수집하고 DB에 저장하는 스케줄러
   * Cron 표현식: 초 분 시 일 월 요일
   * fixedRate: 이전 작업 시작 시점부터 다음 작업 시작 시점까지의 간격 (밀리초)
   */
  @Scheduled(cron = "0 0 3 * * *") // 매일 3시 0분 0초에 실행
  @Transactional
  public void fetchAndSaveRates() {
    System.out.println("🌟 [Scheduler] 환율 데이터 수집 시작: " + java.time.LocalTime.now());

    final LocalDate today = LocalDate.now();

    eximApiClient.fetchExchangeRates()
        .filter(dto -> dto.getResult() == 1) // 성공적인 응답(result=1)만 필터링
        .subscribe(dto -> {
          // 문자열 형태의 매매 기준율에서 쉼표(,) 제거 후 double로 변환
          double rate = Double.parseDouble(dto.getStandardRateString().replace(",", ""));

          // 💡 API 응답 대신 서버의 현재 날짜 (today)를 기준일로 사용
          LocalDate searchDate = today;

          // 💡 Upsert 로직 구현 (통화코드와 날짜 기준으로 이미 있는지 확인)
          ExchangeRate existingRate = exchangeRateRepository
              .findByCurrencyCodeAndSearchDate(dto.getCurrencyCode(), searchDate)
              .orElse(null);

          if (existingRate != null) {
            // 기존 데이터가 있으면 업데이트 (다시 저장하지 않고 엔티티 내부에서 업데이트)
            existingRate.updateRate(rate);
          } else {
            // 없으면 새로 저장
            ExchangeRate newRate = new ExchangeRate(searchDate, dto.getCurrencyCode(), dto.getCurrencyName(), rate);
            exchangeRateRepository.save(newRate);
          }
        });

    System.out.println("✅ [Scheduler] 환율 데이터 수집 완료");
  }
}