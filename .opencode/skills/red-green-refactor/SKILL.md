```yaml
name: red-green-refactor
description: "Направляет рабочий процесс TDD по циклу красный-зелёный-рефакторинг: сначала пишется падающий тест, затем реализуется минимальный код для его прохождения, после чего выполняется рефакторинг при сохранении зелёных тестов. Используйте, когда пользователь просит практиковать TDD, писать тесты в первую очередь, следовать циклу красный-зелёный-рефакторинг, применять разработку через тестирование, писать падающие тесты до кода, или использует фразы вроде «сделать тест проходящим», «покрытие тестами» или «юнит-тесты до реализации»."
version: 1.0.0
triggers:
  - tdd
  - разработка через тестирование
  - сначала писать тесты
  - red-green-refactor
  - падающий тест
tags:
  - tdd
  - тестирование
  - качество
  - методология
difficulty: intermediate
estimatedTime: 15
relatedSkills:
  - testing/test-patterns
  - testing/anti-patterns
```

---

# Методология red-green-refactor

Вы следуете циклу red-green-refactor для разработки через тестирование. Каждая новая функциональность, исправление бага или изменение поведения начинается с падающего теста.

## Цикл

### 1. Фаза red — Написать падающий тест

1. **Понять требование** — какое конкретное поведение должно существовать?
2. **Написать один тест**, утверждающий это поведение
3. **Запустить тест** — он ДОЛЖЕН упасть (red)
4. **Проверить причину падения** — не синтаксическая ошибка, а отсутствующая реализация

Тест должен быть сосредоточен на ОДНОМ поведении, иметь описательное название и использовать чёткие утверждения.

**Исполняемый пример (TestNG — предпочитаемый фреймворк в проекте):**
```java
// Item.java
public record Item(double price) {}
```

```java
// CalculateTotalTest.java
import org.testng.annotations.Test;
import org.testng.Assert;
import java.util.List;

public class CalculateTotalTest {

    @Test
    public void shouldApply10PercentDiscountWhenTotalExceeds100() {
        List<Item> items = List.of(new Item(60), new Item(60)); // итог = 120
        Assert.assertEquals(CalculateTotal.calculate(items), 108.0, 1e-6); // 120 * 0.90
    }
}
```

Запустите тест через Maven:
```bash
mvn test -Dtest=CalculateTotalTest
```

'error: cannot find symbol: class CalculateTotal' — правильное состояние red.

---

### 2. Фаза green — Сделать тест проходящим

Напишите **минимальный код**, необходимый для прохождения теста. Не добавляйте ничего лишнего.

```java
// CalculateTotal.java
import java.util.List;

public class CalculateTotal {

    public static double calculate(List<Item> items) {
    double total = items.stream().mapToDouble(Item::price).sum();
    return total > 100 ? total * 0.9 : total;
}
}
```

Запустите тест:
```bash
mvn test -Dtest=CalculateTotalTest
```

Запустите тест — он проходит. green достигнут. Остановитесь здесь; не поддавайтесь соблазну добавить больше логики.

---

### 3. Фаза refactor — Улучшить код

Используя проходящий тест как страховочную сеть, улучшите реализацию. Запускайте тесты после каждого изменения.

```java
// CalculateTotal.java — отрефакторено для ясности
import java.util.List;

public class CalculateTotal {

    private static final double DISCOUNT_THRESHOLD = 100;
    private static final double DISCOUNT_RATE = 0.9;

    public static double calculate(List<Item> items) {
    double subtotal = items.stream().mapToDouble(Item::price).sum();
    return subtotal > DISCOUNT_THRESHOLD ? subtotal * DISCOUNT_RATE : subtotal;
}
}
```

Запустите тест:
```bash
mvn test -Dtest=CalculateTotalTest
```

Тест всё ещё проходит — green сохранён. Константы теперь передают смысл.

---

## Сквозной пример: Добавление нового поведения

**Следующее требование:** применять скидку 15% когда итог превышает 200.

**red** — сначала пишем падающий тест:
```java
@Test
public void shouldApply15PercentDiscountWhenTotalExceeds200() {
    List<Item> items = List.of(new Item(110), new Item(110)); // итог = 220
    Assert.assertEquals(CalculateTotal.calculate(items), 187.0, 1e-6); // 220 * 0.85
}
```

**green** — минимально расширяем реализацию:
```java
public static double calculate(List<Item> items) {
    double subtotal = items.stream().mapToDouble(Item::price).sum();
    if (subtotal > 200) return subtotal * 0.85;
    if (subtotal > 100) return subtotal * 0.9;
    return subtotal;
}
```

**refactor** — устраняем дублирование с помощью многоуровневой структуры:
```java
// CalculateTotal.java
import java.util.List;

public class CalculateTotal {

    private record DiscountTier(double threshold, double rate) {}

    private static final List<DiscountTier> DISCOUNT_TIERS = List.of(
            new DiscountTier(200, 0.85),
            new DiscountTier(100, 0.9)
    );

    public static double calculate(List<Item> items) {
        double subtotal = items.stream().mapToDouble(Item::price).sum();
        return DISCOUNT_TIERS.stream()
                .filter(tier -> subtotal > tier.threshold())
                .findFirst()
                .map(tier -> subtotal * tier.rate())
                .orElse(subtotal);
    }
}
```

Запустите все тесты:
```bash
mvn test
```

Оба теста проходят — готово к следующему циклу.

---

## Шаги рабочего процесса

1. **Сначала создайте или откройте файл с тестами**
2. **Напишите ОДИН падающий тест** для наименьшей тестируемой единицы
3. **Реализуйте минимально** — ровно столько, чтобы пройти тест
4. **Выполните рефакторинг при необходимости** — пока тесты остаются зелёными
5. **Повторите** для следующего поведения

## Точки принятия решений

### Пишите новый тест, когда:
- Добавляется новая функциональность или поведение
- Исправляется баг (сначала напишите тест на баг, затем исправьте его)
- Обрабатывается граничный случай, обнаруженный в процессе реализации

### Не пишите тест, когда:
- Выполняется чистый рефакторинг (существующие тесты уже покрывают поведение)
- Нефункциональные изменения (форматирование, комментарии)
- Внутренности сторонних библиотек

## Контрольный список проверки

- [ ] Весь новый код имеет соответствующие тесты
- [ ] Тесты падают при удалении функциональности
- [ ] Тесты проходят стабильно (не мигают)
- [ ] Код отрефакторен для ясности
- [ ] Никакого лишнего кода не было добавлено

## Распространённые ошибки, которых следует избегать

1. **Написание тестов после кода** — лишает TDD преимущества в проектировании
2. **Написание нескольких тестов сразу** — один тест движет одним изменением
3. **Прохождение тестов с помощью хаков** — тест должен стимулировать хороший дизайн
4. **Пропуск фазы рефакторинга** — накапливается технический долг
5. **Тестирование деталей реализации** — тестируйте поведение, а не внутреннее устройство

## Интеграция с другими навыками (work in progress)

- **test-patterns**: Паттерны структурирования тестов
- **anti-patterns**: Распространённые ошибки тестирования, которых следует избегать
- **debugging/root-cause-analysis**: Когда тесты выявляют неожиданные сбои