package lab.jason.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EximApiDto {

  // API 응답 필드와 매핑
  @JsonProperty("result")
  private int result; // 성공: 1, 실패: 2

  @JsonProperty("cur_unit")
  private String currencyCode; // 통화 코드 (예: USD)

  @JsonProperty("cur_nm")
  private String currencyName; // 통화 명 (예: 미국 달러)

  @JsonProperty("ttb")
  private String ttb; // TTB (전신환 매입율)

  @JsonProperty("tts")
  private String tts; // TTS (전신환 매도율)

  // 💡 이 필드를 사용하겠습니다.
  @JsonProperty("deal_bas_r")
  private String standardRateString; // 매매 기준율 (문자열로 옴)

  // 이 외에도 다른 필드가 있을 수 있습니다.
}