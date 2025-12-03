package lab.jason.exchange.client;

import lab.jason.exchange.dto.EximApiDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux; // 비동기 스트림 (여러 응답을 받을 때 사용)

import java.util.List;

@Service
public class EximApiClient {

  private final WebClient webClient;
  private final String apiKey;

  public EximApiClient(WebClient webClient, @Value("${exchange.api.key}") String apiKey) {
    this.webClient = webClient;
    this.apiKey = apiKey;
  }

  /**
   * 한국수출입은행 API를 호출하여 최신 환율 정보를 가져옵니다.
   * 
   * @return API 응답 DTO 리스트 (Flux를 사용하여 비동기로 데이터를 처리)
   */
  public Flux<EximApiDto> fetchExchangeRates() {

    // 💡 URL 파라미터 구성 (인증키, 조회일자, 데이터 타입 등)
    String today = java.time.format.DateTimeFormatter.BASIC_ISO_DATE.format(java.time.LocalDate.now());

    return webClient.get()
        // 💡 API 경로 및 쿼리 파라미터 설정
        .uri(uriBuilder -> uriBuilder
            .queryParam("authkey", apiKey)
            .queryParam("searchdate", today) // 오늘 날짜로 조회 시도
            .queryParam("data", "AP01") // 데이터 타입 (지정)
            .build())
        .retrieve()
        // 💡 응답 타입: List<EximApiDto> 형태의 JSON 배열
        .bodyToMono(new ParameterizedTypeReference<List<EximApiDto>>() {
        })
        .flatMapIterable(list -> list) // List를 Flux 스트림으로 변환
        .onErrorResume(e -> { // 오류 발생 시 에러 로깅 후 빈 스트림 반환
          System.err.println("환율 API 호출 실패: " + e.getMessage());
          return Flux.empty();
        });
  }
}