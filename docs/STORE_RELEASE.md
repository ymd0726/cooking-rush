# バーガークラッシュ Google Play 公開手順

この手順書は 2026年11月28日時点で、Google の公式ヘルプを確認して作りました。Google Play のルールは毎年変わるので、申請の直前に下の「参考資料」のリンクも確認してください。

## 1. アプリ化のしくみ（このリポジトリで用意したもの）

| 用意したもの | 場所 | 役割 |
|---|---|---|
| Android アプリのプロジェクト | `android/`、`capacitor.config.json`、`package.json` | Capacitor 8 で `index.html` をアプリに内蔵する。対象 API レベル 36（Android 16）、最低 Android 7.0 |
| 自動ビルド | `.github/workflows/android.yml` | GitHub Actions でアプリをビルド。署名鍵を登録すればストア提出用の `.aab` も作る |
| PWA 対応 | `manifest.webmanifest`、`sw.js`、`icons/` | Web 版を「ホーム画面に追加」でアプリのように使え、2回目からは電波なしで遊べる |
| プライバシーポリシー | `privacy.html` | ゲームの「せってい」画面の下からも開ける |
| ストア掲載用の画像 | `store/` | アイコン 512×512、フィーチャーグラフィック 1024×500、スクリーンショット 5枚（1080×1920） |

### なぜ TWA ではなく Capacitor にしたか

Web ゲームを Google Play に出す方法は主に2つあります。

- **TWA（Bubblewrap / PWABuilder）**: Web サイトを Chrome で全画面表示するアプリ。サイトのドメインの一番上（`ymd0726.github.io/.well-known/assetlinks.json`）に確認用ファイルを置く必要があり、今の `ymd0726.github.io/cooking-rush/` の置き方だと別リポジトリ（`ymd0726.github.io`）が必要。また毎回ネットからページを読む。
- **Capacitor（今回採用）**: `index.html` をアプリの中に入れてしまう方式。ドメインの確認ファイルが要らず、最初から完全にオフラインで動き、Web サイトの公開状態にも左右されない。同じプロジェクトで将来 iPhone 版（App Store）も作れる。

このゲームは画像も音も `index.html` 1ファイルに入っているので、アプリに丸ごと入れる Capacitor の方が向いています。

## 2. 確認した Google Play の主な要件

| 要件 | 内容 | このアプリの状態 |
|---|---|---|
| 対象 API レベル | 2026年8月31日以降、新しいアプリと更新は Android 16（API 36）以上が必須 | ✅ 36 |
| 個人アカウントのテスト | 2023年11月13日以降に作った個人の開発者アカウントは、**12人以上のテスターが14日間続けて参加するクローズドテスト**を終えないと一般公開できない | ⚠️ テスターを12人以上（余裕をみて15人ほど）集める必要あり |
| プライバシーポリシー | 全アプリ必須。Play Console の所定欄に URL を入れ、**アプリ内にもリンクか本文を置く** | ✅ ページ作成・アプリ内リンク済み。運営者名と連絡先の記入が必要 |
| ファミリー向けポリシー | 対象年齢に子ども（13歳未満）を含めると適用。広告 ID などの端末識別子の送信禁止、位置情報の権限禁止、承認されていない SDK の禁止など | ✅ 広告・解析・外部送信・特別な権限なし |
| データセーフティ | 集めるデータを申告するフォーム | ✅ 「データを収集・共有しない」で申告できる |
| 画面の端まで表示 | API 36 では強制。ステータスバー等に重ならないよう対応が必要 | ✅ 対応済み |

## 3. ymd さんにやってもらうこと

### ① パッケージ名を決める（**最初のアップロード後は変更不可**）

いまは `io.github.ymd0726.burgercrush` にしています。変えたい場合は、最初のアップロードより前に言ってください。

### ② プライバシーポリシーを仕上げて公開する

1. `privacy.html` の「8. お問い合わせ」と英語版の Contact にある `【運営者名】` と `【連絡先メールアドレス】` を書き換える（ストアに表示される開発者名と同じ名前にする。メールアドレスはストアにも公開されるので、専用のものを作るのがおすすめ）
2. GitHub の `cooking-rush` リポジトリ → Settings → Pages → Branch を `main`・`/ (root)` にして Save
3. 数分後に https://ymd0726.github.io/cooking-rush/privacy.html が開けば OK（この URL を Play Console に入れます）

### ③ 署名鍵（アップロード鍵）を作る

Java が入っているパソコンで、次を実行します（Android Studio を入れると Java も入ります）。

```sh
keytool -genkeypair -v -keystore burger-crush-upload.keystore -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

パスワードと名前などを聞かれるので答えます。できた `burger-crush-upload.keystore` とパスワードは、**なくすと更新が面倒になるので、パソコン以外にもバックアップ**してください（リポジトリには入れないでください）。

### ④ 署名鍵を GitHub に登録する

リポジトリ → Settings → Secrets and variables → Actions → New repository secret で、次の4つを登録します。

| 名前 | 中身 |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | 鍵ファイルを文字に変換したもの。Mac: `base64 -i burger-crush-upload.keystore \| pbcopy` でコピーされる／Windows（PowerShell）: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("burger-crush-upload.keystore")) \| Set-Clipboard` |
| `ANDROID_KEYSTORE_PASSWORD` | 鍵ファイルのパスワード |
| `ANDROID_KEY_ALIAS` | `upload` |
| `ANDROID_KEY_PASSWORD` | 鍵のパスワード（聞かれなかった場合は上と同じ） |

登録後、リポジトリ → Actions → 「Android build」→ Run workflow で実行すると、結果ページ下の Artifacts に `app-release.aab`（ストア提出用）と `app-release.apk`（自分の Android 端末で試す用）ができます。

> 署名鍵を登録しなくても、試し用の `app-debug.apk` は毎回できます。Android 端末に入れて動作を確認できます。

### ⑤ Google Play Console に登録してアプリを作る

1. https://play.google.com/console で**個人**の開発者アカウントを作成（登録料 25 米ドル・1回のみ。本人確認と、Android 端末での確認があります）
2. 「アプリを作成」→ アプリ名「バーガークラッシュ」、ゲーム、無料
3. **ストアの掲載情報**: 下の「掲載文の案」と `store/` の画像を使う
4. **ポリシー → アプリのコンテンツ** で次を回答
   - プライバシーポリシー: ②の URL
   - 広告: 含まない
   - アプリへのアクセス: すべての機能が制限なしで利用可能
   - コンテンツのレーティング: アンケートに回答（暴力・課金・ユーザー間のやりとり・個人情報の共有、どれも「いいえ」）
   - ターゲットユーザー: 子どもに遊んでほしい場合は 13歳未満の年齢層も選ぶ（ファミリー向けポリシーが適用されますが、このアプリは要件を満たす作りです）
   - データセーフティ: 「データを収集しない」「共有しない」
   - そのほか（政府アプリ、金融、健康など）: 該当なし
5. **テスト → クローズドテスト** に `.aab` をアップロードし、テスターのメールアドレス（Google アカウント）を12人以上登録。テスターに参加用リンクを送り、全員が参加してから **14日間** 待つ
6. 14日たったら「本番環境へのアクセスを申請」→ 審査（数日〜1週間ほど）→ 公開

### ⑥ 更新するとき

1. ゲームを直したら `index.html` の `GAME_VERSION` と `sw.js` の `CACHE` の番号を上げる
2. `android/app/build.gradle` の `versionCode` を1つ上げ、`versionName` を `GAME_VERSION` と合わせる
3. Actions でできた新しい `.aab` を Play Console にアップロード

## 4. 掲載文の案

- **アプリ名**（30文字まで）: バーガークラッシュ
- **簡単な説明**（80文字まで）: ハンバーガー屋さんになって、注文どおりにバーガーを作ろう！子どもも遊べるお料理ゲーム
- **詳しい説明**:

```
ハンバーガー屋さんになって、どんどん来るお客さんをさばこう！

お客さんの注文を見て、パティを焼いて、バンズや具材をのせて、ハンバーガーを完成させよう。
ポテトやドリンクのサイドメニューもあるよ。焦がさないように気をつけてね！

■ あそびかた
・グリルをタップしてパティを焼く
・焼けたら取って、注文どおりに具材を重ねる
・お客さんに渡したら売上アップ！

■ 特長
・はじめてでも安心。ロボシェフが一緒に作り方を教えてくれるチュートリアル
・むずかしさは「簡単」「普通」「辛口」の3段階。小さな子どもから大人まで遊べる
・全10ステージ＋毎日ちがうお題のカレンダーモード
・売上をためて、おみせで食材を仕入れよう
・広告なし、アプリ内課金なし
・インターネットにつながっていなくても遊べる
```

## 5. iPhone（App Store）について

同じ Capacitor プロジェクトに `npx cap add ios` で iPhone 版を追加できます。ただし Mac と Xcode、Apple Developer Program（年 99 米ドル）が必要で、審査ガイドライン 4.2（最低限の機能）にも注意が要ります。Google Play で公開できてから検討するのがおすすめです。

## 参考資料

- [Google Play の対象 API レベルの要件](https://developer.android.com/google/play/requirements/target-sdk)
- [新しい個人デベロッパー アカウントのアプリのテスト要件](https://support.google.com/googleplay/android-developer/answer/14151465)
- [ファミリー向けポリシー](https://support.google.com/googleplay/android-developer/answer/9893335)
- [ユーザーデータ ポリシー（プライバシーポリシー）](https://support.google.com/googleplay/android-developer/answer/10144311)
- [ターゲットユーザーとアプリのコンテンツの設定](https://support.google.com/googleplay/android-developer/answer/9867159)
- [ストアの掲載情報の画像の要件](https://support.google.com/googleplay/android-developer/answer/9866151)
- [Capacitor: Android の対象 SDK](https://capacitorjs.com/docs/android/setting-target-sdk)、[SystemBars（画面の端までの表示）](https://capacitorjs.com/docs/apis/system-bars)
- [TWA の Digital Asset Links について](https://developer.chrome.com/docs/android/trusted-web-activity/android-for-web-devs)
