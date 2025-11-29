package lab.jason.to_do_list.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Todo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // 할 일 ID (PK)

	@Column(nullable = false)
	private String content; // 할 일 내용

	@Column(columnDefinition = "boolean default false")
	private boolean completed; // 완료 여부 (기본값: false)

	public Todo(String content) {
		this.content = content;
		this.completed = false; // 기본값
	}
}
