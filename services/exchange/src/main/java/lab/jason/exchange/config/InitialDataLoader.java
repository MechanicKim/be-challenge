package lab.jason.exchange.config;

import lab.jason.exchange.repository.ExchangeRateRepository;
import lab.jason.exchange.service.ExchangeRateScheduler;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class InitialDataLoader implements CommandLineRunner {

  private final ExchangeRateRepository exchangeRateRepository;
  private final ExchangeRateScheduler exchangeRateScheduler;

  public InitialDataLoader(ExchangeRateRepository exchangeRateRepository, ExchangeRateScheduler exchangeRateScheduler) {
    this.exchangeRateRepository = exchangeRateRepository;
    this.exchangeRateScheduler = exchangeRateScheduler;
  }

  /**
   * 💡 애플리케이션 시작 직후 실행되는 메서드
   */
  @Override
  public void run(String... args) throws Exception {
    // 1. DB에 저장된 ExchangeRate 레코드 수를 확인합니다.
    if (exchangeRateRepository.count() == 0) {
      System.out.println("🚨 [Startup] DB에 환율 데이터가 없습니다. 초기 데이터 수집을 시작합니다.");

      // 2. 데이터가 없으면 스케줄러의 수집 메서드를 즉시 호출합니다.
      // 이 호출은 WebClient를 사용하므로 논블로킹 방식으로 외부 API를 호출합니다.
      exchangeRateScheduler.fetchAndSaveRates();
    } else {
      System.out.println("✅ [Startup] DB에 이미 환율 데이터가 존재합니다. 스케줄러만 대기합니다.");
    }
  }
}