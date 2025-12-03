package lab.jason.exchange.repository;

import lab.jason.exchange.domain.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
  // 💡 통화코드와 기준일로 특정 환율 데이터를 찾는 메서드 (Upsert 로직에 사용)
  Optional<ExchangeRate> findByCurrencyCodeAndSearchDate(String currencyCode, LocalDate searchDate);

  // 💡 최신 데이터 조회를 위해 통화코드만으로 찾기 (최신 날짜를 찾기 위해 별도의 쿼리가 필요할 수 있지만, 여기선 간단히)
  Optional<ExchangeRate> findTopByCurrencyCodeOrderBySearchDateDesc(String currencyCode);
}