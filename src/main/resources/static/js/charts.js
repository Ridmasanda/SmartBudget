/**
 * Chart.js helper functions for SmartBudget dashboards and reports.
 */
(function () {
    "use strict";

    function formatCurrency(value) {
        const num = Number(value || 0);
        return "LKR " + num.toLocaleString("en-US", {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        });
    }

    window.SmartBudgetCharts = {
        renderIncomeExpenseBar: function (canvasId, labels, incomes, expenses) {
            const canvas = document.getElementById(canvasId);
            if (!canvas || typeof Chart === "undefined") {
                return;
            }
            new Chart(canvas, {
                type: "bar",
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: "Income",
                            data: incomes,
                            backgroundColor: "rgba(16, 185, 129, 0.85)",
                            borderColor: "#10b981",
                            borderWidth: 1,
                            borderRadius: 6,
                            maxBarThickness: 36
                        },
                        {
                            label: "Expenses",
                            data: expenses,
                            backgroundColor: "rgba(239, 68, 68, 0.82)",
                            borderColor: "#ef4444",
                            borderWidth: 1,
                            borderRadius: 6,
                            maxBarThickness: 36
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    interaction: {
                        mode: "index",
                        intersect: false
                    },
                    plugins: {
                        legend: {
                            position: "top",
                            labels: {
                                usePointStyle: true,
                                boxWidth: 10
                            }
                        },
                        tooltip: {
                            callbacks: {
                                label: function (ctx) {
                                    return ctx.dataset.label + ": " + formatCurrency(ctx.parsed.y);
                                }
                            }
                        }
                    },
                    scales: {
                        x: {
                            grid: {
                                display: false
                            }
                        },
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: function (val) {
                                    return "LKR " + Number(val).toLocaleString("en-US");
                                }
                            }
                        }
                    }
                }
            });
        },

        renderCategoryDoughnut: function (canvasId, labels, amounts, colors) {
            const canvas = document.getElementById(canvasId);
            if (!canvas || typeof Chart === "undefined" || !labels || labels.length === 0) {
                return;
            }
            new Chart(canvas, {
                type: "doughnut",
                data: {
                    labels: labels,
                    datasets: [
                        {
                            data: amounts,
                            backgroundColor: colors,
                            borderColor: "#ffffff",
                            borderWidth: 2,
                            hoverOffset: 8
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: "62%",
                    plugins: {
                        legend: {
                            position: "bottom",
                            labels: {
                                usePointStyle: true,
                                boxWidth: 10,
                                padding: 14
                            }
                        },
                        tooltip: {
                            callbacks: {
                                label: function (ctx) {
                                    const total = ctx.dataset.data.reduce(function (a, b) {
                                        return Number(a) + Number(b);
                                    }, 0);
                                    const value = Number(ctx.parsed || 0);
                                    const pct = total > 0 ? ((value / total) * 100).toFixed(1) : "0.0";
                                    return ctx.label + ": " + formatCurrency(value) + " (" + pct + "%)";
                                }
                            }
                        }
                    }
                }
            });
        }
    };
})();
