# Forest Friends — Android 라이브 배경화면 프로토타입

검은 여우 Ember, 노란 다람쥐 Moss, 하얀 수달 Ripple이 살아 움직이는 2D 숲속 라이브 배경화면 프로젝트입니다.

## 이번 버전에서 구현한 내용
- Kotlin Canvas 기반 2D 동화풍 숲, 나무, 꽃, 폭포와 연못
- Ember: 검은 여우, 회색 배, 파란 불꽃 꼬리와 흔들림
- Moss: 노란 다람쥐, 초록 잎 장식, 큰 꼬리. 기본 장면에서 잠자는 모습
- Ripple: 하얀 수달, 꼬리 끝의 큰 물방울과 흔들림 (등딱지 없음)
- 캐릭터의 가벼운 상하 움직임과 상호작용 위치 변화
- 30초간 무입력 시 수면 상태
- 터치 위치에 반응하는 캐릭터 위치 이동
- 자동/수동 계절·날씨·시간대 설정, 캐릭터 크기 조절
- 홈 화면 라이브 배경화면 서비스 및 설정 진입

## 아직 구현되지 않은 기능
- 최종 고품질 캐릭터 투명 PNG 스프라이트와 행동별 프레임 애니메이션
- 완성된 캐릭터별 걷기/달리기/놀이/터치 반응 상태 머신
- 실제 자연음·캐릭터 효과음 파일 및 음량 조절
- 완성된 계절별 그래픽 변화, 설정 백업/복원
- 갤럭시 Z Fold 실기기 호환성·배터리·발열 검증

`design/reference/`의 이미지는 디자인 참고용입니다. `design/animation/ANIMATION_PLAN_KO.md`에 최종 프레임 제작 규격을 정리했습니다. 참고용 생성 이미지 시트는 배경과 구획을 정리해야 하므로 앱에 직접 사용하는 최종 스프라이트가 아닙니다.

## GitHub에서 APK 자동 빌드
1. GitHub에서 새 Public repository를 만듭니다.
2. ZIP 압축을 푼 뒤 프로젝트 폴더 안의 모든 파일과 숨김 폴더 `.github`를 저장소 루트에 업로드합니다.
3. Actions 탭에서 `Build Forest Friends APK`를 선택하고 `Run workflow`를 실행합니다.
4. 성공한 실행 기록의 Artifacts에서 `ForestFriends-debug-apk`를 다운로드합니다.

Public 저장소는 소스가 공개됩니다. Debug APK는 개인 테스트용이며 스토어 배포용 서명 릴리스 APK가 아닙니다. GitHub 무료 사용량 정책이 적용됩니다.

## 빌드 환경
- Android Gradle Plugin 8.7.3 / Kotlin 2.0.21 / Gradle 8.9 / JDK 17
- compileSdk 35 / minSdk 26

이 환경에서 Android SDK가 없어 로컬 APK 빌드 및 실제 기기 테스트는 수행하지 못했습니다. GitHub Actions 빌드 결과를 확인해야 합니다.
