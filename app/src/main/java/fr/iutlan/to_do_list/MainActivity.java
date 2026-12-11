package fr.iutlan.to_do_list;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

/**
 * Activité principale : elle relie les actions de l'écran aux données des tâches.
 * L'interface est construite en Java (pas dans activity_main.xml) afin que les
 * vues de la liste puissent être créées et rafraîchies à partir de {@link #tasks}.
 *
 * Départ de l'application : {@link #onCreate(Bundle)}.
 * Pour le fonctionnement général d'une Activity :
 * <a href="https://developer.android.com/guide/components/activities/intro-activities">guide Android sur les Activity</a>.
 */
public class MainActivity extends AppCompatActivity {
    /** Toutes les tâches chargées en mémoire pendant l'utilisation de l'application. */
    private final ArrayList<Task> tasks = new ArrayList<>();
    /** Conteneur où {@link #renderTasks()} ajoute les cartes de tâches. */
    private LinearLayout content;
    /** Texte du compteur de progression, actualisé quand la liste change. */
    private TextView countLabel;
    /** Filtre choisi en haut de l'écran : Toutes, À faire ou Terminées. */
    private String filter = "Toutes";
    private final int ink = Color.rgb(31, 41, 55), muted = Color.rgb(112, 122, 138);
    private final int purple = Color.rgb(102, 83, 235), canvas = Color.rgb(247, 248, 252);

    /** Modèle simple : un objet Task représente une ligne enregistrable dans la liste. */
    private static class Task {
        String title, description, due, startTime, endTime, status;
        boolean done;
        Task(String title, String description, String due, String startTime, String endTime, String status) {
            this.title = title; this.description = description; this.due = due;
            this.startTime = startTime; this.endTime = endTime; this.status = status;
            this.done = "Terminée".equals(status);
        }
    }

    /** Premier point d'entrée de l'écran : charge les tâches, prépare des exemples si besoin, puis affiche l'accueil. */
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.enableEdgeToEdge(getWindow());
        loadTasks();
        if (tasks.isEmpty()) addExamples();
        showHome();
    }

    /**
     * Construit l'écran d'accueil et branche ses boutons.
     * Les vues sont créées ici en Java; {@link #renderTasks()} remplit ensuite la zone de liste.
     * Les marges reçues dans le listener gardent le contenu sous les barres système.
     * Doc Android : <a href="https://developer.android.com/develop/ui/views/layout/edge-to-edge">affichage edge-to-edge et insets</a>.
     */
    private void showHome() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(canvas);
        root.setPadding(dp(22), dp(12), dp(22), 0); root.setClipToPadding(true); root.setId(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int statusBarId = getResources().getIdentifier("status_bar_height", "dimen", "android");
            int statusBarHeight = statusBarId == 0 ? 0 : getResources().getDimensionPixelSize(statusBarId);
            int topInset = Math.max(bars.top, statusBarHeight);
            v.setPadding(dp(22), topInset + dp(12), dp(22), bars.bottom + dp(8)); return insets;
        });
        LinearLayout toolbar = row(); toolbar.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("✓", 17, Color.WHITE, true); logo.setGravity(Gravity.CENTER);
        GradientDrawable badge = shape(purple, 14); logo.setBackground(badge); toolbar.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout brand = column(); brand.setPadding(dp(11), 0, 0, 0);
        brand.addView(text("MA JOURNÉE", 11, muted, true)); brand.addView(text("Mes tâches", 21, ink, true));
        toolbar.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        MaterialButton add = new MaterialButton(this); add.setText("+  Nouvelle"); add.setTextSize(13); add.setTextColor(Color.WHITE); add.setCornerRadius(dp(14)); add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(purple));
        add.setOnClickListener(v -> showTaskForm(null)); toolbar.addView(add); root.addView(toolbar);

        LinearLayout heading = column(); heading.setPadding(0, dp(28), 0, dp(18));
        heading.addView(text("Organisez vos idées.", 25, ink, true));
        TextView subtitle = text("Un petit pas à la fois, tout est sous contrôle.", 13, muted, false); subtitle.setPadding(0, dp(7), 0, 0); heading.addView(subtitle); root.addView(heading);

        MaterialCardView stats = card(20); LinearLayout stat = row(); stat.setGravity(Gravity.CENTER_VERTICAL); stat.setPadding(dp(17), dp(15), dp(17), dp(15));
        TextView check = text("✦", 23, purple, true); check.setGravity(Gravity.CENTER); check.setBackground(shape(Color.rgb(241,239,255), 14)); stat.addView(check, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout statTexts = column(); statTexts.setPadding(dp(13), 0, 0, 0); statTexts.addView(text("Votre progression", 13, muted, false)); countLabel = text("", 19, ink, true); statTexts.addView(countLabel); stat.addView(statTexts); stats.addView(stat);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.bottomMargin = dp(21); root.addView(stats, sp);

        LinearLayout titleRow = row(); titleRow.setGravity(Gravity.CENTER_VERTICAL); titleRow.addView(text("À faire", 19, ink, true), new LinearLayout.LayoutParams(0,-2,1));
        titleRow.addView(text("AUJOURD’HUI", 10, muted, true)); root.addView(titleRow);
        HorizontalScrollView filters = new HorizontalScrollView(this); filters.setHorizontalScrollBarEnabled(false); filters.setFillViewport(false);
        LinearLayout chips = row(); chips.setPadding(0, dp(13), 0, dp(13));
        String[] names = {"Toutes", "À faire", "Terminées"};
        for (String name : names) { MaterialButton chip = new MaterialButton(this); chip.setText(name); chip.setTextSize(12); chip.setMinHeight(dp(36)); chip.setMinimumHeight(dp(36)); chip.setInsetTop(0); chip.setInsetBottom(0); chip.setCornerRadius(dp(18)); boolean selected = filter.equals(name); chip.setTextColor(selected ? Color.WHITE : muted); chip.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selected ? purple : Color.WHITE)); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, dp(36)); cp.rightMargin = dp(8); chips.addView(chip, cp); chip.setOnClickListener(v -> {filter=name; showHome();}); }
        filters.addView(chips); root.addView(filters);

        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); content = column(); scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        ViewCompat.requestApplyInsets(root);
        renderTasks();
    }

    /**
     * Trie et affiche les tâches selon le filtre courant, puis relie chaque ligne à ses actions.
     * Après une modification, appeler {@link #showHome()} reconstruit l'écran et rappelle cette méthode.
     */
    private void renderTasks() {
        content.removeAllViews(); int done = 0; for (Task t : tasks) if (t.done) done++;
        if (countLabel != null) countLabel.setText(done + " tâche" + (done == 1 ? "" : "s") + " terminée" + (done == 1 ? "" : "s") + " sur " + tasks.size());
        int shown = 0;
        ArrayList<Task> orderedTasks = new ArrayList<>(tasks);
        Collections.sort(orderedTasks, (a, b) -> {
            int dateOrder = a.due.compareTo(b.due);
            return dateOrder != 0 ? dateOrder : a.startTime.compareTo(b.startTime);
        });
        for (Task task : orderedTasks) {
            if (filter.equals("À faire") && task.done || filter.equals("Terminées") && !task.done) continue;
            shown++;
            MaterialCardView item = card(18); LinearLayout row = row(); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(13), dp(14), dp(10), dp(14));
            CheckBox cb = new CheckBox(this); cb.setButtonTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{purple, Color.rgb(194,200,211)})); cb.setChecked(task.done); row.addView(cb, new LinearLayout.LayoutParams(dp(38), dp(42)));
            LinearLayout info = column(); info.setPadding(dp(8),0,dp(4),0); TextView name = text(task.title, 15, task.done ? muted : ink, true); if (task.done) name.setPaintFlags(name.getPaintFlags() | 16); info.addView(name);
            boolean overdue = !task.done && isOverdue(task);
            TextView meta = text(displayDate(task.due) + "  ·  " + task.startTime + "–" + task.endTime + "  ·  " + (overdue ? "En retard" : task.status), 12, overdue ? Color.rgb(208, 70, 78) : muted, false); meta.setPadding(0,dp(6),0,0); info.addView(meta);
            row.addView(info, new LinearLayout.LayoutParams(0,-2,1)); TextView delete = text("⌫", 21, Color.rgb(208, 70, 78), false); delete.setGravity(Gravity.CENTER); row.addView(delete, new LinearLayout.LayoutParams(dp(38),dp(38)));
            item.addView(row); LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1,-2); ip.bottomMargin=dp(10); content.addView(item,ip);
            cb.setOnClickListener(v->{task.done=cb.isChecked(); task.status=task.done?"Terminée":"À faire"; saveTasks(); showHome();});
            row.setOnClickListener(v->showDetails(task));
            delete.setOnClickListener(v->confirmDelete(task));
        }
        if (shown == 0) { LinearLayout empty = column(); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(22),dp(42),dp(22),dp(42)); empty.addView(text("✦",28,purple,true)); empty.addView(text("Tout est à jour !",17,ink,true)); TextView msg=text("Ajoutez une tâche pour commencer.",13,muted,false); msg.setPadding(0,dp(7),0,0); empty.addView(msg); content.addView(empty); }
        View spacer = new View(this); content.addView(spacer,new LinearLayout.LayoutParams(1,dp(14)));
    }

    /** Ouvre la fiche d'une tâche; ses boutons permettent de fermer, supprimer ou modifier. */
    private void showDetails(Task task) {
        LinearLayout panel = column(); panel.setPadding(dp(24),dp(14),dp(24),dp(8));
        TextView eyebrow=text("DÉTAIL DE LA TÂCHE",11,purple,true); eyebrow.setPadding(0,0,0,dp(10)); panel.addView(eyebrow);
        panel.addView(text(task.title,24,ink,true)); addDetail(panel,"DATE ET HORAIRE",displayDate(task.due) + " · " + task.startTime + "–" + task.endTime); addDetail(panel,"STATUT",task.status);
        addDetail(panel,"DESCRIPTION",task.description.isEmpty()?"Aucune description.":task.description);
        new MaterialAlertDialogBuilder(this).setView(panel).setNegativeButton("Fermer",(d,w)->{}).setNeutralButton("Supprimer",(d,w)->new MaterialAlertDialogBuilder(this).setTitle("Supprimer cette tâche ?").setMessage("Cette action ne peut pas être annulée.").setNegativeButton("Annuler",null).setPositiveButton("Supprimer",(di,wi)->{tasks.remove(task);saveTasks();showHome();}).show()).setPositiveButton("Modifier",(d,w)->showTaskForm(task)).show();
    }

    /** Demande confirmation avant de retirer une tâche, puis sauvegarde et rafraîchit la liste. */
    private void confirmDelete(Task task) {
        new MaterialAlertDialogBuilder(this).setTitle("Supprimer cette tâche ?")
                .setMessage("« " + task.title + " » sera supprimée définitivement.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    tasks.remove(task);
                    saveTasks();
                    showHome();
                }).show();
    }

    private void addDetail(LinearLayout box,String label,String value){TextView l=text(label,10,muted,true);l.setPadding(0,dp(18),0,dp(5));box.addView(l);box.addView(text(value,15,ink,false));}

    /**
     * Affiche le formulaire d'ajout ou de modification.
     * Si {@code editing} vaut null, on crée une tâche; sinon, on préremplit et modifie celle reçue.
     * Les sélecteurs utilisent les composants Android {@link DatePickerDialog} et {@link TimePickerDialog}.
     * Docs : <a href="https://developer.android.com/reference/android/app/DatePickerDialog">DatePickerDialog</a>
     * et <a href="https://developer.android.com/reference/android/app/TimePickerDialog">TimePickerDialog</a>.
     */
    private void showTaskForm(Task editing) {
        LinearLayout panel=column(); panel.setPadding(dp(22),dp(8),dp(22),dp(2)); panel.addView(text(editing==null?"Nouvelle tâche":"Modifier la tâche",22,ink,true));
        TextView hint=text("Ajoutez les détails pour ne rien oublier.",13,muted,false);hint.setPadding(0,dp(5),0,dp(14));panel.addView(hint);
        EditText title=field("Titre de la tâche",false); title.setText(editing==null?"":editing.title); panel.addView(title);
        EditText description=field("Description (facultatif)",true); description.setText(editing==null?"":editing.description); LinearLayout.LayoutParams descriptionParams=new LinearLayout.LayoutParams(-1,dp(100));descriptionParams.topMargin=dp(10);panel.addView(description,descriptionParams);
        TextView date=new TextView(this); date.setTextSize(14);date.setTextColor(ink);date.setPadding(dp(14),dp(15),dp(14),dp(15));date.setBackground(shape(Color.rgb(246,247,250),14)); final String[] chosen={editing==null?todayKey():editing.due};date.setText("Date  ·  " + displayDate(chosen[0]) + "  ▣"); LinearLayout.LayoutParams datep=new LinearLayout.LayoutParams(-1,-2);datep.topMargin=dp(10);panel.addView(date,datep);
        date.setOnClickListener(v->{Calendar c=Calendar.getInstance();new DatePickerDialog(this,(view,y,m,d)->{Calendar chosenDate=Calendar.getInstance();chosenDate.set(y,m,d);chosen[0]=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(chosenDate.getTime());date.setText("Date  ·  " + displayDate(chosen[0]) + "  ▣");},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();});
        LinearLayout times=row(); final String[] start={editing==null?"09:00":editing.startTime}, end={editing==null?"10:00":editing.endTime};
        TextView startButton=timeButton("Début",start[0]), endButton=timeButton("Fin",end[0]);
        LinearLayout.LayoutParams timeParams=new LinearLayout.LayoutParams(0,-2,1);timeParams.topMargin=dp(9);timeParams.rightMargin=dp(5);times.addView(startButton,timeParams);
        LinearLayout.LayoutParams endParams=new LinearLayout.LayoutParams(0,-2,1);endParams.topMargin=dp(9);endParams.leftMargin=dp(5);times.addView(endButton,endParams);panel.addView(times);
        startButton.setOnClickListener(v->pickTime(startButton,"Début",start));endButton.setOnClickListener(v->pickTime(endButton,"Fin",end));
        Spinner status=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"À faire","En cours","Terminée"});status.setAdapter(adapter);String initial=editing==null?"À faire":editing.status;status.setSelection(initial.equals("En cours")?1:initial.equals("Terminée")?2:0);LinearLayout.LayoutParams statusp=new LinearLayout.LayoutParams(-1,dp(50));statusp.topMargin=dp(8);panel.addView(status,statusp);
        ScrollView wrap=new ScrollView(this);wrap.addView(panel);
        MaterialAlertDialogBuilder dialog=new MaterialAlertDialogBuilder(this).setView(wrap).setNegativeButton("Annuler",null).setPositiveButton(editing==null?"Ajouter la tâche":"Enregistrer",null);
        // Le bouton Enregistrer est remplacé après affichage pour garder le formulaire ouvert si une validation échoue.
        androidx.appcompat.app.AlertDialog shown=dialog.create();shown.setOnShowListener(v->{shown.getButton(-1).setOnClickListener(btn->{String value=title.getText().toString().trim();if(value.isEmpty()){title.setError("Saisissez un titre");return;}if(start[0].compareTo(end[0])>=0){new MaterialAlertDialogBuilder(this).setMessage("L’heure de fin doit être après l’heure de début.").setPositiveButton("OK",null).show();return;}Runnable save=()->{if(editing==null)tasks.add(0,new Task(value,description.getText().toString().trim(),chosen[0],start[0],end[0],status.getSelectedItem().toString()));else{editing.title=value;editing.description=description.getText().toString().trim();editing.due=chosen[0];editing.startTime=start[0];editing.endTime=end[0];editing.status=status.getSelectedItem().toString();editing.done=editing.status.equals("Terminée");}saveTasks();shown.dismiss();showHome();};Task conflict=findConflict(chosen[0],start[0],end[0],editing);if(conflict!=null){new MaterialAlertDialogBuilder(this).setTitle("Horaire déjà occupé").setMessage("« " + conflict.title + " » se déroule de " + conflict.startTime + " à " + conflict.endTime + " le " + displayDate(conflict.due) + ". Veux-tu quand même enregistrer cette tâche ?").setNegativeButton("Modifier l’horaire",null).setPositiveButton("Enregistrer quand même",(d,w)->save.run()).show();}else save.run();});});shown.show();
    }

    private EditText field(String hint,boolean multiline){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(14);e.setTextColor(ink);e.setHintTextColor(muted);e.setPadding(dp(14),dp(10),dp(14),dp(10));e.setSingleLine(!multiline);e.setInputType(multiline?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);e.setBackground(shape(Color.rgb(246,247,250),14));return e;}

    /** Ajoute quelques exemples uniquement au premier lancement, quand aucune tâche n'est enregistrée. */
    private void addExamples(){Calendar tomorrow=Calendar.getInstance();tomorrow.add(Calendar.DAY_OF_MONTH,1);Calendar next=Calendar.getInstance();next.add(Calendar.DAY_OF_MONTH,3);tasks.add(new Task("Préparer le projet Java","Relire les consignes et organiser les premières étapes.",todayKey(),"09:00","10:00","En cours"));tasks.add(new Task("Faire les courses","Pain, fruits et quelques essentiels.",dateKey(tomorrow),"09:00","10:00","À faire"));tasks.add(new Task("Réviser les cours","Revoir les notes de cette semaine.",dateKey(next),"17:00","18:00","À faire"));saveTasks();}
    /** Relit le JSON local et reconstruit les objets Task au démarrage. */
    private void loadTasks(){SharedPreferences p=getSharedPreferences("todo",MODE_PRIVATE);try{JSONArray a=new JSONArray(p.getString("tasks","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String raw=o.optString("due");Task t=new Task(o.optString("title"),o.optString("description"),normalizeDate(raw),o.optString("startTime","09:00"),o.optString("endTime","10:00"),o.optString("status","À faire"));t.done=o.optBoolean("done",false);tasks.add(t);}}catch(Exception ignored){tasks.clear();}}
    /**
     * Convertit la liste de tâches en tableau JSON et le stocke localement.
     * Doc Android : <a href="https://developer.android.com/training/data-storage/shared-preferences">SharedPreferences</a>;
     * objets JSON : <a href="https://developer.android.com/reference/org/json/JSONObject">JSONObject</a>.
     */
    private void saveTasks(){JSONArray a=new JSONArray();try{for(Task t:tasks){JSONObject o=new JSONObject();o.put("title",t.title);o.put("description",t.description);o.put("due",t.due);o.put("startTime",t.startTime);o.put("endTime",t.endTime);o.put("status",t.status);o.put("done",t.done);a.put(o);}}catch(Exception ignored){}getSharedPreferences("todo",MODE_PRIVATE).edit().putString("tasks",a.toString()).apply();}

    private TextView timeButton(String label,String value){TextView b=new TextView(this);b.setText(label+"  ·  "+value+"  ◷");b.setTextSize(14);b.setTextColor(ink);b.setGravity(Gravity.CENTER);b.setPadding(dp(6),dp(15),dp(6),dp(15));b.setBackground(shape(Color.rgb(246,247,250),14));return b;}
    /** Affiche le sélecteur d'heure puis remet la valeur choisie dans le bouton du formulaire. */
    private void pickTime(TextView button,String label,String[] value){String[] parts=value[0].split(":");int hour=Integer.parseInt(parts[0]),minute=Integer.parseInt(parts[1]);new TimePickerDialog(this,(view,h,m)->{value[0]=String.format(Locale.ROOT,"%02d:%02d",h,m);button.setText(label+"  ·  "+value[0]+"  ◷");},hour,minute,true).show();}
    /**
     * Retourne la première tâche non terminée qui chevauche le créneau proposé le même jour.
     * Les heures HH:mm peuvent être comparées comme du texte car elles sont toujours complétées par des zéros.
     */
    private Task findConflict(String date,String start,String end,Task editing){for(Task other:tasks){if(other==editing||other.done||!date.equals(other.due))continue;if(start.compareTo(other.endTime)<0&&end.compareTo(other.startTime)>0)return other;}return null;}
    private String todayKey(){return dateKey(Calendar.getInstance());}
    private String dateKey(Calendar c){return new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(c.getTime());}
    private String normalizeDate(String raw){if(raw==null||raw.isEmpty())return todayKey();if(raw.matches("\\d{4}-\\d{2}-\\d{2}"))return raw;if(raw.equalsIgnoreCase("Aujourd’hui"))return todayKey();if(raw.equalsIgnoreCase("Demain")){Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_MONTH,1);return dateKey(c);}try{Date d=new SimpleDateFormat("dd MMM yyyy",Locale.FRENCH).parse(raw);if(d!=null)return new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).format(d);}catch(Exception ignored){}return todayKey();}
    private String displayDate(String key){try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.ROOT).parse(key);if(d!=null)return new SimpleDateFormat("EEE d MMM",Locale.FRENCH).format(d);}catch(Exception ignored){}return key;}
    private boolean isOverdue(Task task){String today=todayKey();if(task.due.compareTo(today)<0)return true;if(task.due.compareTo(today)>0)return false;String now=new SimpleDateFormat("HH:mm",Locale.ROOT).format(new Date());return task.endTime.compareTo(now)<0;}

    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private MaterialCardView card(int radius){MaterialCardView c=new MaterialCardView(this);c.setRadius(dp(radius));c.setCardElevation(dp(1));c.setCardBackgroundColor(Color.WHITE);c.setStrokeWidth(dp(1));c.setStrokeColor(Color.rgb(238,240,245));return c;}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}
