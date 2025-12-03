package lab.jason.exchange.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor
public class ExchangeRate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 💡 여러 통화 중 유니크하게 식별하기 위해 2개의 필드를 PK처럼 사용 (JPA에서는 @Id는 하나지만 로직상 유니크)
	@Column(nullable = false)
	private LocalDate searchDate; // 검색 기준일

	@Column(nullable = false, length = 10)
	private String currencyCode; // 통화 코드 (예: USD, JPY)

	@Column(nullable = false)
	private String currencyName; // 통화 명 (예: 미국 달러)

	@Column(nullable = false)
	private double standardRate; // 매매 기준율 (더블형으로 저장)

	public ExchangeRate(LocalDate searchDate, String currencyCode, String currencyName, double standardRate) {
		this.searchDate = searchDate;
		this.currencyCode = currencyCode;
		this.currencyName = currencyName;
		this.standardRate = standardRate;
	}

	// 💡 업데이트 로직 (Upsert 시 사용)
	public void updateRate(double standardRate) {
		this.standardRate = standardRate;
	}
}