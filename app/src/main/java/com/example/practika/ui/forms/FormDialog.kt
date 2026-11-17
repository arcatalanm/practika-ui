package com.example.practika.ui.forms
import com.example.practika.ui.components.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.practika.ui.viewmodel.*
import com.example.practika.core.validation.ChileanRun

@Composable fun FormDialog(spec: FormSpec,busy: Boolean,error: String?,close: ()->Unit,save: (Map<String,String>)->Unit) {
    val values=remember(spec) { mutableStateMapOf<String,String>().apply { putAll(spec.initial) } }
    Dialog(close,properties=DialogProperties(usePlatformDefaultWidth=false,dismissOnBackPress=!busy,dismissOnClickOutside=!busy)) {
        Surface(Modifier.fillMaxWidth().padding(16.dp).heightIn(max=700.dp).imePadding(),shape=androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Text(spec.title,fontSize=25.sp,fontWeight=FontWeight.Bold)
                spec.fields.filter { it.visible(values) }.forEach { field ->
                    if (field.type == "toggle") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween,
                            verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                            Text(field.label, Modifier.weight(1f))
                            Switch(checked=values[field.key].toBoolean(), onCheckedChange={ values[field.key]=it.toString() }, enabled=!busy,
                                modifier=Modifier.semantics { contentDescription=field.label })
                        }
                    } else if(field.type=="datetime") {
                        DateTimeField(field.label, values[field.key].orEmpty(), !busy) { values[field.key] = it }
                    } else if(field.type=="select") {
                        var expanded by remember(field.key) { mutableStateOf(false) }
                        Text(field.label,fontWeight=FontWeight.Bold)
                        Box { OutlinedButton({expanded=true},Modifier.fillMaxWidth(),enabled=!busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text(field.choices.firstOrNull { it.value==values[field.key] }?.label ?: "Seleccionar…")}
                            DropdownMenu(expanded,{expanded=false},Modifier.heightIn(max=280.dp)) { field.choices.forEach { choice -> DropdownMenuItem(text={Text(choice.label)},onClick={values[field.key]=choice.value;expanded=false}) } }
                        }
                    } else {
                        val value=values[field.key].orEmpty()
                        val runError=if(field.type=="run" && value.isNotBlank()) runCatching { ChileanRun.parse(value) }.exceptionOrNull()?.message else null
                        OutlinedTextField(value,{values[field.key]=it},label={Text(field.label)},modifier=Modifier.fillMaxWidth(),enabled=!busy,
                            minLines=if(field.type=="multiline")3 else 1,singleLine=field.type!="multiline",isError=runError!=null,
                            supportingText=if(field.type=="run") { { Text(runError ?: "Ingresa el RUN completo, con o sin puntos y guion.") } } else null,
                            visualTransformation=if(field.type=="password")PasswordVisualTransformation() else VisualTransformation.None,
                            keyboardOptions=KeyboardOptions(keyboardType=when(field.type){"number"->KeyboardType.Number;"run"->KeyboardType.Ascii;"decimal"->KeyboardType.Decimal;"email"->KeyboardType.Email;"password"->KeyboardType.Password;"url"->KeyboardType.Uri;else->KeyboardType.Text}))
                    }
                }
                if(error!=null)Text(error,color=MaterialTheme.colorScheme.error)
                val validRun=spec.fields.filter { it.type=="run" }.all { runCatching { ChileanRun.parse(values[it.key].orEmpty()) }.isSuccess }
                ActionButton(if(busy)"Guardando…" else if(spec.title.startsWith("¿Eliminar"))"Eliminar" else spec.submitLabel,!busy && validRun){save(values.toMap())}
                TextButton(close,enabled=!busy,modifier=Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Cancelar")}
            }
        }
    }
}

@Composable fun DateTimeField(label: String, value: String, enabled: Boolean, onChange: (String) -> Unit) {
    val context = LocalContext.current
    val date = runCatching { java.time.LocalDateTime.parse(value) }.getOrNull()
    val initial = date ?: java.time.LocalDateTime.now()
    val display = date?.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) ?: "Seleccionar fecha y hora"
    Text(label, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = {
        android.app.DatePickerDialog(context, { _, year, month, day ->
            android.app.TimePickerDialog(context, { _, hour, minute ->
                onChange(java.time.LocalDateTime.of(year, month + 1, day, hour, minute).toString())
            }, initial.hour, initial.minute, true).show()
        }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
    }, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(display) }
}
