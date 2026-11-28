package io.github.ymd0726.burgercrush;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 画面の端まで描画し、ステータスバー等の高さは CSS の --safe-area-inset-* で避ける
        // (Capacitor SystemBars の推奨設定。Android 15 以降はもともとこの表示になる)
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
    }
}
