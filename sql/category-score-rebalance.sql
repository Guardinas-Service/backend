-- =============================================================================
-- 워게임 카테고리/점수 일괄 재조정 (1회성 수동 스크립트)
-- =============================================================================
--
-- 목적
--   전체 카탈로그 20문제(기존 15 + 신규 5)의 카테고리 5종 재분류와 점수 재산정을
--   한 번에 적용한다. 워게임 수정용 관리자 API(PATCH)가 아직 없어서 손으로 돌려야 한다.
--
-- 전제
--   * 카테고리 5행은 애플리케이션 부팅 시 config/CategorySeeder가 자동 생성한다.
--     아래 INSERT는 시더를 아직 안 돌린 DB에서도 이 스크립트만으로 동작하도록 넣어둔 보험이며,
--     ON CONFLICT DO NOTHING이라 여러 번 돌려도 안전하다.
--   * UPDATE는 wargames.title로 매칭한다. 제목은 Guardians-wargames 각 문제의
--     info.txt "문제 제목"을 기준으로 했다. 등록 시 다른 제목을 썼다면 매칭이 0건이 되므로,
--     반드시 아래 검증 쿼리로 확인할 것.
--   * 트랜잭션으로 감쌌다. 확인 후 COMMIT 할 것.
--
-- ⚠️ 점수 변경은 소급 적용되지 않는다
--   submitFlag가 정답 시점에 wargame.score를 user_stats.score에 더하는 구조라,
--   여기서 점수를 바꿔도 이미 푼 사용자의 누적 점수는 그대로다. 즉 같은 문제인데
--   푼 시점에 따라 얻은 점수가 달라진다. 아직 배포 전이라 실제 풀이 데이터가 없어
--   지금은 문제가 없지만, 운영 시작 후에 다시 돌린다면 solved_wargames 기준으로
--   user_stats.score를 재계산하는 작업이 별도로 필요하다.
--
-- 난이도 조정
--   Format String Lab: 하 → MEDIUM. 스택 오프셋을 찾아야 하는 바이너리 익스플로잇이라
--   다른 EASY 문제들보다 확연히 어렵다.
--
-- 티어 설계 (Tier.java: SILVER 2000 / GOLD 3000 / PLATINUM 5000, 가입 시 1000점 시작)
--   카탈로그 총점 5110점 → 전체 클리어 시 6110점.
--   대략 20% 달성에 SILVER, 39%에 GOLD, 78%에 PLATINUM.
--   (이 총점이 4000 아래로 내려가면 PLATINUM이 100% 클리어로도 도달 불가능해진다.)
-- =============================================================================

BEGIN;

-- 1. 카테고리 5종 보장 (시더가 이미 만들었다면 아무 일도 일어나지 않음)
INSERT INTO categories (name, description) VALUES
  ('Injection',                '인젝션 — SQL/NoSQL/커맨드 인젝션, SSTI 등 입력값이 명령·쿼리로 해석되는 취약점'),
  ('XSS',                      '크로스 사이트 스크립팅 — 클라이언트 측 스크립트 삽입'),
  ('Auth & Access Control',    '인증/접근 제어 — 무차별 대입, 취약한 JWT, IDOR, LFI 등 권한·인증 우회'),
  ('Crypto & Forensics',       '암호학/포렌식 — 고전 암호, RSA, 스테가노그래피'),
  ('Server-Side Exploitation', '서버 사이드 익스플로잇 — 파일 업로드, 역직렬화, SSRF, 포맷 스트링')
ON CONFLICT (name) DO NOTHING;

-- 2. 문제별 카테고리 / 난이도 / 점수 적용
--    Injection (5문제)
UPDATE wargames SET score=150, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Injection')
 WHERE title='SQL Injection Lab - Easy';

UPDATE wargames SET score=300, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Injection')
 WHERE title='SQL Injection Lab - Medium';

UPDATE wargames SET score=180, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Injection')
 WHERE title='NoSQL Injection Lab - Easy';

UPDATE wargames SET score=180, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Injection')
 WHERE title='RCE Lab - Easy';

UPDATE wargames SET score=320, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Injection')
 WHERE title='SSTI Lab - Template Injection (중급)';

--    XSS (3문제)
UPDATE wargames SET score=150, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='XSS')
 WHERE title='XSS Lab - Easy';

UPDATE wargames SET score=280, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='XSS')
 WHERE title='XSS Lab - Medium';

UPDATE wargames SET score=300, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='XSS')
 WHERE title='XSS Lab - Cookie 훔치기';

--    Auth & Access Control (4문제)
UPDATE wargames SET score=180, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Auth & Access Control')
 WHERE title='Brute Force Lab - Easy';

UPDATE wargames SET score=350, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Auth & Access Control')
 WHERE title='JWT Lab - Medium';

UPDATE wargames SET score=150, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Auth & Access Control')
 WHERE title='IDOR Lab - Easy';

UPDATE wargames SET score=150, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Auth & Access Control')
 WHERE title='LFI Lab - Easy';

--    Crypto & Forensics (4문제)
UPDATE wargames SET score=120, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Crypto & Forensics')
 WHERE title='Crypto Lab - Caesar Cipher';

UPDATE wargames SET score=280, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Crypto & Forensics')
 WHERE title='Crypto Lab - XOR + Base64 (중급)';

UPDATE wargames SET score=700, difficulty='HARD',
       category_id=(SELECT id FROM categories WHERE name='Crypto & Forensics')
 WHERE title='RSA Lab - Cube Root (High)';

UPDATE wargames SET score=120, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Crypto & Forensics')
 WHERE title='Stego Lab - Easy';

--    Server-Side Exploitation (4문제)
UPDATE wargames SET score=180, difficulty='EASY',
       category_id=(SELECT id FROM categories WHERE name='Server-Side Exploitation')
 WHERE title='File Upload RCE - Easy';

UPDATE wargames SET score=350, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Server-Side Exploitation')
 WHERE title='Deserialization Lab - Load Settings';

UPDATE wargames SET score=320, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Server-Side Exploitation')
 WHERE title='SSRF Lab - URL Preview';

-- 난이도 상향: 하 → MEDIUM
UPDATE wargames SET score=350, difficulty='MEDIUM',
       category_id=(SELECT id FROM categories WHERE name='Server-Side Exploitation')
 WHERE title='Format String Lab - Easy';

-- =============================================================================
-- 검증 — COMMIT 전에 반드시 확인할 것
-- =============================================================================

-- (1) 매칭 실패한 문제가 없는지: 아래가 0행이어야 정상.
--     행이 나오면 그 워게임의 title이 info.txt와 다르게 등록된 것이다.
SELECT id, title, score, difficulty, category_id
  FROM wargames
 WHERE category_id NOT IN (SELECT id FROM categories WHERE name IN
       ('Injection','XSS','Auth & Access Control','Crypto & Forensics','Server-Side Exploitation'))
    OR category_id IS NULL;

-- (2) 카테고리별 문제 수: 전부 3 이상이어야 한다.
--     3 미만이면 해당 카테고리의 마스터리 뱃지가 영구 미달성 상태가 된다.
SELECT c.name, COUNT(w.id) AS wargame_count, COALESCE(SUM(w.score), 0) AS total_score
  FROM categories c
  LEFT JOIN wargames w ON w.category_id = c.id
 GROUP BY c.name
 ORDER BY c.name;

-- (3) 카탈로그 총점: 5110 기대. 4000 미만이면 PLATINUM 도달 불가.
SELECT SUM(score) AS catalog_total_score, COUNT(*) AS wargame_count FROM wargames;

-- (4) 마스터리 뱃지가 전부 카테고리에 연결됐는지 (시더가 처리하지만 확인용).
--     category_id가 NULL인 카테고리 뱃지는 절대 지급되지 않는다.
SELECT name, category_id FROM badges ORDER BY id;

-- 확인 끝났으면 COMMIT, 문제 있으면 ROLLBACK.
COMMIT;
