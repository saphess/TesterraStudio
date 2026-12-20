(function () {

    // Завершаем предыдущий режим выбора, если он ещё активен
    if (window.testerraPicker?.active) {
        window.testerraPicker.stop();
    }

    // Элемент, на который наведён курсор
    let hoveredElement = null;

    // Состояние режима выбора, доступное из Java
    window.testerraPicker = {
        active: true,
        cancelled: false,
        selectedElement: null,
        stop: stopPicker
    };

    // Создаём отдельный блок для подсветки элемента
    const overlay = document.createElement("div");

    Object.assign(overlay.style, {
        position: "fixed",
        border: "2px solid #2196F3",
        backgroundColor: "rgba(33, 150, 243, 0.15)",
        pointerEvents: "none",
        boxSizing: "border-box",
        zIndex: "2147483647",
        display: "none"
    });

    // Создаём текстовую подпись над рамкой
    const label = document.createElement("div");

    Object.assign(label.style, {
        position: "absolute",
        bottom: "100%",
        left: "0",
        backgroundColor: "#2196F3",
        color: "#FFFFFF",
        fontSize: "12px",
        fontFamily: "monospace",
        padding: "4px 6px",
        whiteSpace: "nowrap",
        pointerEvents: "none"
    });

    overlay.appendChild(label);
    document.documentElement.appendChild(overlay);

    // Подсвечиваем элемент при перемещении мыши
    function onMouseMove(event) {

        hoveredElement = event.target;

        if (!(hoveredElement instanceof Element)) {
            return;
        }

        // Получаем координаты и размеры элемента
        const rect = hoveredElement.getBoundingClientRect();

        Object.assign(overlay.style, {
            top: rect.top + "px",
            left: rect.left + "px",
            width: rect.width + "px",
            height: rect.height + "px",
            display: "block"
        });

        // Получаем атрибуты элемента
        const tagName = hoveredElement.tagName.toLowerCase();
        const id = hoveredElement.getAttribute("id");
        const testId = hoveredElement.getAttribute("data-testid");

        // Формируем текст подписи
        let labelText = tagName;

        if (testId) {
            labelText += ` | data-testid="${testId}"`;
        }

        if (id) {
            labelText += ` | id="${id}"`;
        }

        label.textContent = labelText;

        // Если сверху недостаточно места,
        // размещаем подпись снизу
        const showBelow = rect.top < label.offsetHeight;

        label.style.bottom = showBelow ? "auto" : "100%";
        label.style.top = showBelow ? "100%" : "auto";
    }

    // Блокируем стандартное действие
    // и распространение события
    function blockMouseEvent(event) {

        event.preventDefault();
        event.stopImmediatePropagation();
    }

    // Обрабатываем выбор элемента левой кнопкой мыши
    function onClick(event) {

        if (event.button !== 0 ||
            !(event.target instanceof Element)) {
            return;
        }

        blockMouseEvent(event);

        const element = event.target;

        // Сохраняем информацию о выбранном элементе
        window.testerraPicker.selectedElement = {
            tagName: element.tagName.toLowerCase(),
            id: element.getAttribute("id"),
            testId: element.getAttribute("data-testid"),
            className: element.getAttribute("class"),
            text: element.textContent.trim(),
            outerHTML: element.outerHTML
        };

        // Завершаем режим выбора
        stopPicker();
    }

    // Отменяем выбор при нажатии Escape
    function onKeyDown(event) {

        if (event.key === "Escape") {

            event.preventDefault();
            event.stopImmediatePropagation();

            window.testerraPicker.cancelled = true;

            stopPicker();
        }
    }

    // Удаляем обработчики событий и подсветку
    function stopPicker() {

        document.removeEventListener(
            "mousemove", onMouseMove, true
        );

        document.removeEventListener(
            "mousedown", blockMouseEvent, true
        );

        document.removeEventListener(
            "mouseup", blockMouseEvent, true
        );

        document.removeEventListener(
            "click", onClick, true
        );

        document.removeEventListener(
            "keydown", onKeyDown, true
        );

        overlay.remove();

        hoveredElement = null;

        window.testerraPicker.active = false;
    }

    // Регистрируем обработчики на стадии захвата события
    document.addEventListener(
        "mousemove", onMouseMove, true
    );

    document.addEventListener(
        "mousedown", blockMouseEvent, true
    );

    document.addEventListener(
        "mouseup", blockMouseEvent, true
    );

    document.addEventListener(
        "click", onClick, true
    );

    document.addEventListener(
        "keydown", onKeyDown, true
    );

    console.log("TesterraStudio: Element picker activated.");

})();