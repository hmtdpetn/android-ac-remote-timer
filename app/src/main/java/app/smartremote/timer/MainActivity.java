package app.smartremote.timer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import app.smartremote.timer.ir.AcProtocol;
import app.smartremote.timer.ir.AcState;
import app.smartremote.timer.ir.BrandProtocolLibrary;
import app.smartremote.timer.ir.DaikinProtocolLibrary;
import app.smartremote.timer.ir.IrFrame;
import app.smartremote.timer.ir.IrTransmitter;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class MainActivity extends Activity {
    private static final String TAG = "SmartRemoteUi";
    private List<AcProtocol> candidates = DaikinProtocolLibrary.all();
    private String selectedBrand = "大金";
    private ConsumerIrManager irManager;
    private boolean hasEmitter;
    private int candidateIndex;
    private int candidateStage;
    private String activeRemoteId;
    private AcState editingState;
    private int editorHour;
    private int editorMinute;
    private boolean editorDaily;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window window = getWindow();
        window.setStatusBarColor(Color.WHITE);
        window.setNavigationBarColor(Ui.BG);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        try { hasEmitter = irManager != null && irManager.hasIrEmitter(); }
        catch (RuntimeException exception) { hasEmitter = false; }
        showHome();
    }

    @Override public void onBackPressed() {
        if (activeRemoteId != null) showHome(); else showHome();
    }

    private LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 22), Ui.dp(this, 18), Ui.dp(this, 24));
        root.setBackgroundColor(Ui.BG);
        return root;
    }

    private LinearLayout header(String title, final Runnable back, String action,
                                final Runnable actionRun) {
        LinearLayout row = Ui.row(this);
        if (back != null) {
            Button b = Ui.button(this, "‹", Color.TRANSPARENT, Ui.TEXT);
            b.setTextSize(38);
            Ui.press(b, new View.OnClickListener() {
                @Override public void onClick(View view) { back.run(); }
            });
            row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 52), Ui.dp(this, 58)));
        }
        row.addView(Ui.text(this, title, 22, Ui.TEXT, true),
                new LinearLayout.LayoutParams(0, Ui.dp(this, 58), 1f));
        if (action != null) {
            Button b = Ui.button(this, action, Color.TRANSPARENT, Ui.ACCENT);
            b.setTextSize(30);
            Ui.press(b, new View.OnClickListener() {
                @Override public void onClick(View view) { actionRun.run(); }
            });
            row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 62), Ui.dp(this, 58)));
        }
        return row;
    }

    private ScrollView scroll(LinearLayout content) {
        ScrollView view = new ScrollView(this);
        view.setFillViewport(true);
        view.setClipToPadding(false);
        view.addView(content, new ScrollView.LayoutParams(-1, -2));
        return view;
    }

    private void showHome() {
        activeRemoteId = null;
        LinearLayout root = page();
        root.addView(header("智能遥控", null, "+", new Runnable() {
            @Override public void run() { showBrands(); }
        }));
        root.addView(Ui.text(this, "我的遥控器", 15, Ui.MUTED, false), Ui.matchWrap(this, 10));
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        List<RemoteStore.Remote> remotes = RemoteStore.load(this);
        if (remotes.isEmpty()) list.addView(emptyCard("＋", "还没有遥控器\n点击右上角添加空调"), Ui.matchWrap(this, 20));
        for (RemoteStore.Remote remote : remotes) list.addView(remoteCard(remote), Ui.matchWrap(this, 14));
        root.addView(scroll(list), new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    private View emptyCard(String iconValue, String message) {
        LinearLayout card = Ui.card(this);
        TextView icon = Ui.text(this, iconValue, 42, Ui.ACCENT, false);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon, Ui.matchWrap(this, 12));
        TextView text = Ui.text(this, message, 18, Ui.TEXT, true);
        text.setGravity(Gravity.CENTER);
        card.addView(text, Ui.matchWrap(this, 8));
        return card;
    }

    private View remoteCard(final RemoteStore.Remote remote) {
        LinearLayout card = Ui.card(this);
        LinearLayout row = Ui.row(this);
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(Ui.text(this, remote.name, 19, Ui.TEXT, true));
        labels.addView(Ui.text(this, remote.brand + " · 智能空调",
                14, Ui.MUTED, false), Ui.matchWrap(this, 4));
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView state = Ui.text(this, remote.state.power
                ? temp(remote.state) + "°  " + modeName(remote.state.mode) : "已关闭",
                17, remote.state.power ? Ui.ACCENT : Ui.MUTED, true);
        state.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        row.addView(state, new LinearLayout.LayoutParams(Ui.dp(this, 130), Ui.dp(this, 60)));
        card.addView(row);
        card.addView(Ui.text(this, "点击控制  ·  长按管理", 13, Ui.MUTED, false), Ui.matchWrap(this, 10));
        Ui.press(card, new View.OnClickListener() {
            @Override public void onClick(View view) { showRemote(remote.id); }
        });
        card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override public boolean onLongClick(View view) { showRemoteMenu(remote); return true; }
        });
        return card;
    }

    private void showRemoteMenu(final RemoteStore.Remote remote) {
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle(remote.name)
                .setItems(new String[]{"重命名", "删除遥控器"}, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) renameRemote(remote); else deleteRemote(remote);
                    }
                }).show();
    }

    private void renameRemote(final RemoteStore.Remote remote) {
        final EditText input = new EditText(this);
        input.setText(remote.name);
        input.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle("重命名遥控器").setView(input)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String value = input.getText().toString().trim();
                        if (value.length() > 0) RemoteStore.put(MainActivity.this, remote.withName(value));
                        showHome();
                    }
                }).show();
    }

    private void deleteRemote(final RemoteStore.Remote remote) {
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle("删除“" + remote.name + "”？")
                .setMessage("相关定时任务也会删除。")
                .setNegativeButton("取消", null).setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        RemoteStore.remove(MainActivity.this, remote.id);
                        for (TaskStore.Task task : TaskStore.load(MainActivity.this)) {
                            if (task.remoteId.equals(remote.id)) {
                                ScheduleManager.cancel(MainActivity.this, task.id);
                                TaskStore.remove(MainActivity.this, task.id);
                            }
                        }
                        showHome();
                    }
                }).show();
    }

    private void showBrands() {
        LinearLayout root = page();
        root.addView(header("添加空调", new Runnable() {
            @Override public void run() { showHome(); }
        }, null, null));
        final EditText search = new EditText(this);
        search.setHint("搜索空调品牌");
        search.setSingleLine(true);
        search.setTextSize(17);
        search.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        search.setBackground(Ui.bg(Color.rgb(232, 234, 238), 22, this));
        root.addView(search, new LinearLayout.LayoutParams(-1, Ui.dp(this, 52)));
        root.addView(Ui.text(this, "热门品牌 · 按名称排序", 16, Ui.MUTED, true), Ui.matchWrap(this, 20));
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        renderBrands(list, "");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { renderBrands(list, s.toString()); }
            @Override public void afterTextChanged(Editable editable) { }
        });
        root.addView(scroll(list), new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    private void renderBrands(LinearLayout list, String query) {
        list.removeAllViews();
        String needle = query.trim().toLowerCase(Locale.US);
        for (final String[] brand : BrandProtocolLibrary.brands()) {
            if (needle.length() > 0 && !brand[0].contains(needle)
                    && !brand[1].toLowerCase(Locale.US).contains(needle)) continue;
            LinearLayout card = Ui.card(this);
            LinearLayout row = Ui.row(this);
            LinearLayout labels = new LinearLayout(this);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.addView(Ui.text(this, brand[0], 20, Ui.TEXT, true));
            labels.addView(Ui.text(this, brand[1], 14, Ui.MUTED, false), Ui.matchWrap(this, 2));
            row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
            int candidateCount=BrandProtocolLibrary.forBrand(brand[0]).size();
            row.addView(Ui.text(this, candidateCount+" 个候选  ›", 14, Ui.ACCENT, true));
            card.addView(row);
            Ui.press(card, new View.OnClickListener() {
                @Override public void onClick(View view) {
                    selectedBrand = brand[0];
                    candidates = BrandProtocolLibrary.forBrand(selectedBrand);
                    candidateIndex = 0; candidateStage = 0; showCandidate();
                }
            });
            list.addView(card, Ui.matchWrap(this, 10));
        }
    }

    private void showCandidate() {
        LinearLayout root = page();
        root.addView(header("匹配" + selectedBrand + "空调", new Runnable() {
            @Override public void run() { showBrands(); }
        }, null, null));
        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView progress = Ui.text(this, (candidateIndex + 1) + " / " + candidates.size(), 15, Ui.ACCENT, true);
        progress.setGravity(Gravity.CENTER);
        center.addView(progress, Ui.matchWrap(this, 12));
        TextView title = Ui.text(this, candidateStage == 0 ? "测试电源按键" : "验证模式按键", 25, Ui.TEXT, true);
        title.setGravity(Gravity.CENTER);
        center.addView(title, Ui.matchWrap(this, 14));
        TextView help = Ui.text(this, candidateStage == 0
                ? "移动手机寻找红外角度，并连续点击下方按键。每次点击都会重新发送当前候选。"
                : "保持手机对准空调，点击模式键，观察空调模式是否变化。", 15, Ui.MUTED, false);
        help.setGravity(Gravity.CENTER);
        center.addView(help, Ui.matchWrap(this, 10));
        Button test = candidateStage == 0 ? Ui.powerButton(this, Ui.ACCENT, Color.WHITE)
                : Ui.button(this, "模式", Ui.ACCENT, Color.WHITE);
        if (candidateStage != 0) test.setTextSize(23);
        LinearLayout.LayoutParams testParams = new LinearLayout.LayoutParams(Ui.dp(this, 124), Ui.dp(this, 124));
        testParams.gravity = Gravity.CENTER_HORIZONTAL;
        testParams.topMargin = Ui.dp(this, 36);
        center.addView(test, testParams);
        Ui.press(test, new View.OnClickListener() {
            @Override public void onClick(View view) { sendCandidateTest(); }
        });
        Button previous = Ui.button(this, "‹  上一个候选", Color.TRANSPARENT, Ui.ACCENT);
        previous.setEnabled(candidateIndex > 0);
        previous.setAlpha(candidateIndex > 0 ? 1f : 0.35f);
        Ui.press(previous, new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (candidateIndex > 0) { candidateIndex--; candidateStage = 0; showCandidate(); }
            }
        });
        center.addView(previous, Ui.matchWrap(this, 24));
        root.addView(scroll(center), new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout answer = Ui.card(this);
        TextView question = Ui.text(this, "设备有响应吗？", 19, Ui.TEXT, true);
        question.setGravity(Gravity.CENTER);
        answer.addView(question);
        LinearLayout buttons = Ui.row(this);
        Button no = Ui.button(this, "否", Color.rgb(235, 236, 239), Ui.TEXT);
        Button yes = Ui.button(this, "是", Ui.ACCENT, Color.WHITE);
        buttons.addView(no, Ui.weight(this, 5));
        buttons.addView(yes, Ui.weight(this, 5));
        answer.addView(buttons, Ui.matchWrap(this, 14));
        Ui.press(no, new View.OnClickListener() { @Override public void onClick(View v) { candidateNo(); }});
        Ui.press(yes, new View.OnClickListener() { @Override public void onClick(View v) { candidateYes(); }});
        root.addView(answer, Ui.matchWrap(this, 10));
        setContentView(root);
    }

    private void sendCandidateTest() {
        AcState state = AcState.defaultDaikin().withPower(true);
        if (candidateStage == 1) state = state.withMode(AcState.Mode.DRY);
        transmit(candidates.get(candidateIndex), state, "已发送，请观察空调");
    }

    private void candidateNo() {
        if (candidateIndex < candidates.size() - 1) { candidateIndex++; candidateStage = 0; showCandidate(); }
        else showNoMatch();
    }

    private void candidateYes() {
        if (candidateStage == 0) { candidateStage = 1; showCandidate(); }
        else showMatchComplete();
    }

    private void showNoMatch() {
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle("暂未找到匹配协议")
                .setMessage("可以重新从第 1 个候选测试，或稍后返回。")
                .setNegativeButton("返回品牌", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { showBrands(); }
                }).setPositiveButton("重新测试", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { candidateIndex = 0; candidateStage = 0; showCandidate(); }
                }).show();
    }

    private void showMatchComplete() {
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle("基础按键匹配成功")
                .setMessage("已通过电源和模式验证。可继续测试，或直接命名并使用。")
                .setNegativeButton("继续测试", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { showCandidate(); }
                }).setPositiveButton("直接使用", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { showNaming(); }
                }).show();
    }

    private void showNaming() {
        LinearLayout root = page();
        root.addView(header("配置遥控器", new Runnable() {
            @Override public void run() { showCandidate(); }
        }, null, null));
        LinearLayout visual = Ui.card(this);
        TextView icon = Ui.text(this, "❄", 62, Ui.ACCENT, false);
        icon.setGravity(Gravity.CENTER);
        visual.addView(icon, Ui.matchWrap(this, 24));
        TextView protocol = Ui.text(this, selectedBrand + " · 候选 " + (candidateIndex + 1), 16, Ui.MUTED, false);
        protocol.setGravity(Gravity.CENTER);
        visual.addView(protocol, Ui.matchWrap(this, 8));
        root.addView(visual, Ui.matchWrap(this, 22));
        root.addView(Ui.text(this, "遥控器名称", 15, Ui.MUTED, true), Ui.matchWrap(this, 22));
        final EditText input = new EditText(this);
        input.setHint("例如：客厅" + selectedBrand + "空调"); input.setText(selectedBrand + "空调"); input.setSingleLine(true);
        input.setTextSize(18); input.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        input.setBackground(Ui.bg(Color.WHITE, 20, this));
        root.addView(input, new LinearLayout.LayoutParams(-1, Ui.dp(this, 66)));
        Button save = Ui.button(this, "保存遥控器", Ui.ACCENT, Color.WHITE);
        Ui.press(save, new View.OnClickListener() {
            @Override public void onClick(View view) {
                String name = input.getText().toString().trim();
                if (name.length() == 0) { toast("请输入遥控器名称"); return; }
                RemoteStore.Remote remote = new RemoteStore.Remote(UUID.randomUUID().toString(), name,
                        selectedBrand, candidates.get(candidateIndex).getId(), AcState.defaultDaikin());
                RemoteStore.put(MainActivity.this, remote); showRemote(remote.id);
            }
        });
        root.addView(save, Ui.matchWrap(this, 28));
        setContentView(root);
    }

    private void showRemote(String id) {
        final RemoteStore.Remote remote = RemoteStore.find(this, id);
        if (remote == null) { showHome(); return; }
        activeRemoteId = id; editingState = remote.state;
        LinearLayout root = page();
        root.addView(header(remote.name, new Runnable() {
            @Override public void run() { showHome(); }
        }, "⋮", new Runnable() {
            @Override public void run() { showRemoteMenu(remote); }
        }));
        LinearLayout content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setGravity(Gravity.CENTER);
        TextView temperature = Ui.text(this, editingState.power ? temp(editingState) + "°C" : "— —", 62, Ui.TEXT, true);
        temperature.setGravity(Gravity.CENTER); hero.addView(temperature, Ui.matchWrap(this, 22));
        TextView mode = Ui.text(this, editingState.power ? modeIcon(editingState.mode) + "  " + modeName(editingState.mode)
                : "空调已关闭", 18, Ui.MUTED, false);
        mode.setGravity(Gravity.CENTER); hero.addView(mode, Ui.matchWrap(this, 2));
        TextView details = Ui.text(this, editingState.power ? "风速 " + fanName(editingState.fan)
                + (editingState.swingHorizontal ? "  ·  左右扫风" : "") : "", 14, Ui.MUTED, false);
        details.setGravity(Gravity.CENTER); hero.addView(details, Ui.matchWrap(this, 8));
        content.addView(hero, Ui.matchWrap(this, 2));
        LinearLayout powerCard = Ui.card(this); LinearLayout powerRow = Ui.row(this);
        LinearLayout labels = new LinearLayout(this); labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(Ui.text(this, "空调开关", 20, Ui.TEXT, true));
        labels.addView(Ui.text(this, editingState.power ? "已开启" : "已关闭", 14,
                editingState.power ? Ui.ACCENT : Ui.MUTED, false), Ui.matchWrap(this, 3));
        powerRow.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        Button power = Ui.powerButton(this, editingState.power ? Ui.ACCENT : Color.rgb(238,239,242),
                editingState.power ? Color.WHITE : Ui.TEXT);
        powerRow.addView(power, new LinearLayout.LayoutParams(Ui.dp(this, 66), Ui.dp(this, 66)));
        powerCard.addView(powerRow); content.addView(powerCard, Ui.matchWrap(this, 24));
        Ui.press(power, new View.OnClickListener() {
            @Override public void onClick(View view) { updateAndSend(remote, editingState.withPower(!editingState.power)); }
        });
        if (editingState.power) addControls(content, remote);
        LinearLayout timer = Ui.card(this); LinearLayout timerRow = Ui.row(this);
        timerRow.addView(Ui.text(this, "定时任务", 20, Ui.TEXT, true), new LinearLayout.LayoutParams(0, Ui.dp(this, 54), 1f));
        timerRow.addView(Ui.text(this, taskCount(id) + " 条  ›", 15, Ui.ACCENT, true)); timer.addView(timerRow);
        Ui.press(timer, new View.OnClickListener() { @Override public void onClick(View v) { showTasks(remote.id); }});
        content.addView(timer, Ui.matchWrap(this, 14));
        TextView note = Ui.text(this, "红外为单向通信，页面显示的是 App 最后一次发送的推测状态。", 12, Ui.MUTED, false);
        note.setGravity(Gravity.CENTER); content.addView(note, Ui.matchWrap(this, 18));
        root.addView(scroll(content), new LinearLayout.LayoutParams(-1, 0, 1f)); setContentView(root);
    }

    private void addControls(LinearLayout content, final RemoteStore.Remote remote) {
        LinearLayout card = Ui.card(this); LinearLayout row = Ui.row(this);
        TextView targetLabel=Ui.text(this,"目标温度",17,Ui.TEXT,true);targetLabel.setSingleLine(true);
        row.addView(targetLabel, new LinearLayout.LayoutParams(0, Ui.dp(this, 62), 1f));
        Button down = Ui.button(this, "−", Ui.ACCENT_SOFT, Ui.ACCENT);
        TextView value = Ui.text(this, temp(editingState) + "°C", 23, Ui.TEXT, true); value.setGravity(Gravity.CENTER);
        Button up = Ui.button(this, "+", Ui.ACCENT_SOFT, Ui.ACCENT);
        row.addView(down, new LinearLayout.LayoutParams(Ui.dp(this,58),Ui.dp(this,58)));
        row.addView(value, new LinearLayout.LayoutParams(Ui.dp(this,96),Ui.dp(this,58)));
        row.addView(up, new LinearLayout.LayoutParams(Ui.dp(this,58),Ui.dp(this,58))); card.addView(row);
        content.addView(card, Ui.matchWrap(this, 14));
        Ui.press(down, new View.OnClickListener() { @Override public void onClick(View v) {
            updateAndSend(remote, editingState.withTemperature(Math.max(16f, editingState.temperatureC - 1f))); }});
        Ui.press(up, new View.OnClickListener() { @Override public void onClick(View v) {
            updateAndSend(remote, editingState.withTemperature(Math.min(32f, editingState.temperatureC + 1f))); }});
        GridLayout grid = new GridLayout(this); grid.setColumnCount(2);
        addGrid(grid, "模式\n" + modeName(editingState.mode), new View.OnClickListener() { @Override public void onClick(View v) {
            AcState.Mode[] values = AcState.Mode.values();
            updateAndSend(remote, editingState.withMode(values[(editingState.mode.ordinal()+1)%values.length])); }});
        addGrid(grid, "风速\n" + fanName(editingState.fan), new View.OnClickListener() { @Override public void onClick(View v) {
            AcState.Fan[] values = new AcState.Fan[]{AcState.Fan.AUTO,AcState.Fan.LEVEL_1,AcState.Fan.LEVEL_2,AcState.Fan.LEVEL_3,AcState.Fan.LEVEL_4,AcState.Fan.LEVEL_5};
            int next=0;for(int i=0;i<values.length;i++)if(values[i]==editingState.fan)next=(i+1)%values.length;
            updateAndSend(remote, editingState.withFan(values[next])); }});
        if (supports(remote.protocolId,"swingV")) addGrid(grid, "上下风向\n"
                + (editingState.swingVertical ? "摆动" : "固定"), new View.OnClickListener() { @Override public void onClick(View v) {
            updateAndSend(remote, editingState.withSwingVertical(!editingState.swingVertical)); }});
        if (supports(remote.protocolId,"swingH")) addGrid(grid, "左右风向\n"
                + (editingState.swingHorizontal ? "摆动" : "固定"), new View.OnClickListener() { @Override public void onClick(View v) {
            updateAndSend(remote, editingState.withSwingHorizontal(!editingState.swingHorizontal)); }});
        if (supports(remote.protocolId,"turbo")) addGrid(grid, "强劲\n"+(editingState.turbo?"开启":"关闭"),new View.OnClickListener(){@Override public void onClick(View v){updateAndSend(remote,editingState.withTurbo(!editingState.turbo));}});
        if (supports(remote.protocolId,"quiet")) addGrid(grid, "静音\n"+(editingState.quiet?"开启":"关闭"),new View.OnClickListener(){@Override public void onClick(View v){updateAndSend(remote,editingState.withQuiet(!editingState.quiet));}});
        if (supports(remote.protocolId,"econo")) addGrid(grid, "节能\n"+(editingState.econo?"开启":"关闭"),new View.OnClickListener(){@Override public void onClick(View v){updateAndSend(remote,editingState.withEcono(!editingState.econo));}});
        if (supports(remote.protocolId,"clean")) addGrid(grid, "自清洁\n"+(editingState.mold?"开启":"关闭"),new View.OnClickListener(){@Override public void onClick(View v){updateAndSend(remote,editingState.withMold(!editingState.mold));}});
        content.addView(grid, Ui.matchWrap(this, 14));
    }

    private void addGrid(GridLayout grid, String label, View.OnClickListener listener) {
        Button button = Ui.button(this, label, Color.WHITE, Ui.TEXT); button.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams(); params.width = 0; params.height = Ui.dp(this,104);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(Ui.dp(this,4),Ui.dp(this,4),Ui.dp(this,4),Ui.dp(this,4));
        grid.addView(button, params); Ui.press(button, listener);
    }

    private void updateAndSend(RemoteStore.Remote remote, AcState state) {
        editingState = state; RemoteStore.put(this, remote.withState(state));
        transmit(BrandProtocolLibrary.findById(remote.protocolId), state, "已发送"); showRemote(remote.id);
    }

    private void showTasks(final String remoteId) {
        final RemoteStore.Remote remote = RemoteStore.find(this, remoteId); if (remote == null) { showHome(); return; }
        LinearLayout root = page();
        root.addView(header("定时任务", new Runnable() { @Override public void run() { showRemote(remoteId); }},
                "+", new Runnable() { @Override public void run() { showTaskEditor(remoteId); }}));
        root.addView(Ui.text(this, "到点时手机红外发射端必须对准空调且不能被遮挡。", 14, Ui.MUTED, false), Ui.matchWrap(this,8));
        LinearLayout list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); int count = 0;
        for (final TaskStore.Task task : TaskStore.load(this)) {
            if (!task.remoteId.equals(remoteId)) continue; count++;
            LinearLayout card = Ui.card(this); LinearLayout row = Ui.row(this);
            LinearLayout labels = new LinearLayout(this); labels.setOrientation(LinearLayout.VERTICAL);
            labels.addView(Ui.text(this, two(task.hour)+":"+two(task.minute), 34, Ui.TEXT, true));
            labels.addView(Ui.text(this, task.name+" · "+(task.daily?"每天":"仅一次"),14,Ui.MUTED,false),Ui.matchWrap(this,3));
            labels.addView(Ui.text(this,stateSummary(task.state),13,Ui.MUTED,false),Ui.matchWrap(this,5));
            row.addView(labels,new LinearLayout.LayoutParams(0,-2,1f)); final Switch toggle = new Switch(this);
            toggle.setChecked(task.enabled); row.addView(toggle); card.addView(row);
            toggle.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                TaskStore.Task changed=task.withEnabled(toggle.isChecked()); TaskStore.put(MainActivity.this,changed);
                if(changed.enabled) ScheduleManager.scheduleTask(MainActivity.this,changed); else ScheduleManager.cancel(MainActivity.this,changed.id); }});
            card.setOnLongClickListener(new View.OnLongClickListener(){@Override public boolean onLongClick(View v){
                new AlertDialog.Builder(MainActivity.this).setIcon(getApplicationInfo().icon).setTitle(task.name).setItems(new String[]{"删除任务"},new DialogInterface.OnClickListener(){
                    @Override public void onClick(DialogInterface d,int w){ScheduleManager.cancel(MainActivity.this,task.id);TaskStore.remove(MainActivity.this,task.id);showTasks(remoteId);}}).show();return true;}});
            list.addView(card,Ui.matchWrap(this,12));
        }
        if(count==0) list.addView(emptyCard("◷","还没有定时任务\n点击右上角 ＋ 创建"),Ui.matchWrap(this,24));
        root.addView(scroll(list),new LinearLayout.LayoutParams(-1,0,1f));setContentView(root);
    }

    private void showTaskEditor(final String remoteId) {
        RemoteStore.Remote remote=RemoteStore.find(this,remoteId);if(remote==null){showHome();return;}
        editingState=remote.state;Calendar now=Calendar.getInstance();now.add(Calendar.MINUTE,5);
        editorHour=now.get(Calendar.HOUR_OF_DAY);editorMinute=now.get(Calendar.MINUTE);editorDaily=false;renderTaskEditor(remote);
    }

    private void renderTaskEditor(final RemoteStore.Remote remote) {
        LinearLayout root=page();root.addView(header("新建定时",new Runnable(){@Override public void run(){showTasks(remote.id);}},null,null));
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        final EditText name=new EditText(this);name.setHint("任务名称，例如：睡前制冷");name.setText("空调任务");name.setSingleLine(true);
        name.setTextSize(17);name.setPadding(Ui.dp(this,18),0,Ui.dp(this,18),0);name.setBackground(Ui.bg(Color.WHITE,20,this));
        content.addView(name,new LinearLayout.LayoutParams(-1,Ui.dp(this,64)));
        LinearLayout timeCard=Ui.card(this);final TextView time=Ui.text(this,two(editorHour)+":"+two(editorMinute),46,Ui.TEXT,true);
        time.setGravity(Gravity.CENTER);timeCard.addView(time,Ui.matchWrap(this,8));TextView hint=Ui.text(this,"点击选择小时和分钟",14,Ui.ACCENT,true);
        hint.setGravity(Gravity.CENTER);timeCard.addView(hint,Ui.matchWrap(this,4));
        Ui.press(timeCard,new View.OnClickListener(){@Override public void onClick(View v){new TimePickerDialog(MainActivity.this,new TimePickerDialog.OnTimeSetListener(){
            @Override public void onTimeSet(TimePicker p,int h,int m){editorHour=h;editorMinute=m;time.setText(two(h)+":"+two(m));}},editorHour,editorMinute,true).show();}});
        content.addView(timeCard,Ui.matchWrap(this,16));
        LinearLayout repeatCard=Ui.card(this);LinearLayout repeatRow=Ui.row(this);repeatRow.addView(Ui.text(this,"重复",19,Ui.TEXT,true),new LinearLayout.LayoutParams(0,Ui.dp(this,52),1f));
        final Button repeat=Ui.button(this,"仅一次",Ui.ACCENT_SOFT,Ui.ACCENT);repeatRow.addView(repeat,new LinearLayout.LayoutParams(Ui.dp(this,110),Ui.dp(this,50)));repeatCard.addView(repeatRow);
        Ui.press(repeat,new View.OnClickListener(){@Override public void onClick(View v){editorDaily=!editorDaily;repeat.setText(editorDaily?"每天":"仅一次");}});content.addView(repeatCard,Ui.matchWrap(this,14));
        LinearLayout stateCard=Ui.card(this);stateCard.addView(Ui.text(this,"到点发送完整状态",19,Ui.TEXT,true));
        stateCard.addView(Ui.text(this,stateSummary(editingState),15,Ui.MUTED,false),Ui.matchWrap(this,8));
        stateCard.addView(Ui.text(this,"如需修改，请先返回遥控器调整到目标状态。",12,Ui.MUTED,false),Ui.matchWrap(this,8));content.addView(stateCard,Ui.matchWrap(this,14));
        Button test=Ui.button(this,"测试当前位置（重新发送当前状态）",Color.TRANSPARENT,Ui.ACCENT);test.setBackground(Ui.stroke(Color.TRANSPARENT,1,Ui.ACCENT,18,this));
        Ui.press(test,new View.OnClickListener(){@Override public void onClick(View v){transmit(BrandProtocolLibrary.findById(remote.protocolId),editingState,"测试已发送，请确认空调有提示音");}});content.addView(test,Ui.matchWrap(this,18));
        Button save=Ui.button(this,"保存定时任务",Ui.ACCENT,Color.WHITE);Ui.press(save,new View.OnClickListener(){@Override public void onClick(View v){saveTask(remote,name.getText().toString().trim());}});content.addView(save,Ui.matchWrap(this,12));
        TextView note=Ui.text(this,"保存后请保持手机红外发射端朝向空调。测试按钮只在你点击时发送。",12,Ui.MUTED,false);note.setGravity(Gravity.CENTER);content.addView(note,Ui.matchWrap(this,12));
        root.addView(scroll(content),new LinearLayout.LayoutParams(-1,0,1f));setContentView(root);
    }

    private void saveTask(final RemoteStore.Remote remote,String name) {
        if(name.length()==0)name="空调任务";long trigger=nextTrigger(editorHour,editorMinute);
        TaskStore.Task task=new TaskStore.Task(UUID.randomUUID().toString(),remote.id,name,true,editorDaily,editorHour,editorMinute,trigger,remote.protocolId,editingState);
        TaskStore.put(this,task);if(!ScheduleManager.scheduleTask(this,task)){toast("系统无法创建定时，请检查闹钟权限");return;}
        new AlertDialog.Builder(this).setIcon(getApplicationInfo().icon).setTitle("定时任务已保存").setMessage("请让手机红外发射端保持朝向空调且无遮挡。到点将发送：\n\n"+stateSummary(editingState))
                .setPositiveButton("知道了",new DialogInterface.OnClickListener(){@Override public void onClick(DialogInterface d,int w){showTasks(remote.id);}}).show();
    }

    private boolean transmit(AcProtocol protocol,AcState state,String message) {
        if(!hasEmitter||irManager==null){toast("没有检测到可用红外发射器");return false;}
        try{IrFrame frame=protocol.encode(state);new IrTransmitter(irManager).transmit(frame);Log.i(TAG,"UI_TRANSMIT_SENT=true protocol="+frame.getProtocolId());toast(message);return true;}
        catch(RuntimeException exception){Log.e(TAG,"UI_TRANSMIT_ERROR="+exception.getMessage(),exception);toast("红外发送失败");return false;}
    }

    private int taskCount(String remoteId){int count=0;for(TaskStore.Task t:TaskStore.load(this))if(t.remoteId.equals(remoteId))count++;return count;}
    private long nextTrigger(int hour,int minute){Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,hour);next.set(Calendar.MINUTE,minute);next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);return next.getTimeInMillis();}
    private boolean supports(String id,String feature){
        if(id==null)return false;
        if("swingV".equals(feature))return !id.startsWith("MIDEA_");
        if("swingH".equals(feature))return id.startsWith("DAIKIN_")||id.startsWith("GREE_")||id.startsWith("MITSUBISHI_")||id.startsWith("TCL_")||id.startsWith("HITACHI_")||id.startsWith("ELECTRA_");
        if("turbo".equals(feature))return id.startsWith("GREE_")||id.startsWith("TCL_")||id.startsWith("PANASONIC_")||id.startsWith("ELECTRA_")||id.startsWith("KELON168_");
        if("quiet".equals(feature))return id.startsWith("TCL_")||id.startsWith("PANASONIC_")||id.startsWith("ELECTRA_")||id.startsWith("HITACHI_")||id.startsWith("MIDEA_");
        if("econo".equals(feature))return id.startsWith("GREE_")||id.startsWith("TCL_");
        return "clean".equals(feature)&&id.startsWith("ELECTRA_");
    }
    private String stateSummary(AcState s){return s.power?"开机 · "+modeName(s.mode)+" · "+temp(s)+"°C · 风速 "+fanName(s.fan)+(s.swingHorizontal?" · 左右扫风":""):"关机";}
    private String temp(AcState s){return Integer.toString(Math.round(s.temperatureC));}
    private String two(int v){return v<10?"0"+v:Integer.toString(v);}
    private String modeIcon(AcState.Mode m){return m==AcState.Mode.COOL?"❄":m==AcState.Mode.HEAT?"☀":"◌";}
    private String modeName(AcState.Mode m){switch(m){case AUTO:return"自动";case COOL:return"制冷";case DRY:return"除湿";case HEAT:return"制热";case FAN_ONLY:return"送风";default:return m.name();}}
    private String fanName(AcState.Fan f){switch(f){case AUTO:return"自动";case LEVEL_1:return"低";case LEVEL_2:return"中低";case LEVEL_3:return"中";case LEVEL_4:return"中高";case LEVEL_5:return"高";case QUIET:return"静音";default:return f.name();}}
    private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_SHORT).show();}
}
