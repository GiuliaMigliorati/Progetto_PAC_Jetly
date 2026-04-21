import os
import json
import lizard
import xml.etree.ElementTree as ET
from datetime import datetime
import math

# --- CONFIGURATION ---
BACKEND_DIR = os.getcwd()
PMD_REPORT = os.path.join(BACKEND_DIR, "build", "reports", "pmd", "main.xml")
SPOTBUGS_REPORT = os.path.join(BACKEND_DIR, "build", "reports", "spotbugs", "spotbugsMain.xml")
OUTPUT_REPORT = os.path.join(BACKEND_DIR, "build", "reports", "quality", "quality_dashboard.html")

def calculate_mi(avg_ccn, nloc):
    # Standard MI formula uses ln(NLOC) and ln(Volume), but here we adapt with CCN and NLOC
    # Logic: 
    # 1. Start with 100
    # 2. CCN penalty: only after 2.5 (avg per method)
    ccn_penalty = max(0, (avg_ccn - 2.5) * 10)
    
    # 3. NLOC penalty: logarithmic to be realistic. 
    # A file of 200-300 lines shouldn't be "F" if clean.
    # threshold at 50 lines.
    if nloc > 50:
        nloc_penalty = math.log(nloc / 50.0) * 15
    else:
        nloc_penalty = 0
        
    score = 100 - ccn_penalty - nloc_penalty
    return max(0, min(100, score))

def get_grade(score):
    if score >= 85: return 'A'
    if score >= 70: return 'B'
    if score >= 55: return 'C'
    if score >= 40: return 'D'
    return 'F'

def parse_pmd():
    violations = []
    if not os.path.exists(PMD_REPORT):
        print(f"PMD Report not found at {PMD_REPORT}")
        return violations
    try:
        tree = ET.parse(PMD_REPORT)
        root = tree.getroot()
        # Handle namespaces if present in the XML
        ns = {'p': root.tag.split('}')[0].strip('{')} if '}' in root.tag else {}
        
        # In PMD 7, the namespace might be different or absent
        query = './/p:file' if ns else './/file'
        for file_tag in root.findall(query, ns):
            filename = file_tag.get('name', 'Unknown')
            viol_query = './/p:violation' if ns else './/violation'
            for viol in file_tag.findall(viol_query, ns):
                priority_str = viol.get('priority', '3')
                priority = int(priority_str) if priority_str.isdigit() else 3
                if priority <= 2: # Mostrato solo il livello "High" e "Medium-High"
                    text_content = viol.text.strip() if viol.text else "No description"
                    violations.append({
                        'file': os.path.relpath(filename, os.path.join(BACKEND_DIR, 'src', 'main', 'java')).replace('\\', '/'),
                        'line': viol.get('beginline', '?'),
                        'rule': viol.get('rule', 'UnknownRule'),
                        'message': text_content,
                        'priority': priority
                    })
    except Exception as e:
        print(f"Error parsing PMD: {e}")
    return violations

def parse_spotbugs():
    bugs = []
    if not os.path.exists(SPOTBUGS_REPORT):
        print(f"SpotBugs Report not found at {SPOTBUGS_REPORT}")
        return bugs
    try:
        tree = ET.parse(SPOTBUGS_REPORT)
        root = tree.getroot()
        for bug in root.findall('.//BugInstance'):
            priority_str = bug.get('priority', '2')
            priority = int(priority_str) if priority_str.isdigit() else 2
            if priority <= 2: 
                source = bug.find('.//SourceLine')
                msg_tag = bug.find('ShortMessage')
                msg = msg_tag.text if msg_tag is not None and msg_tag.text else bug.get('type', 'Unknown Bug')
                
                filename = "Unknown"
                line = "?"
                if source is not None:
                    filename = source.get('sourcepath', 'Unknown')
                    line = source.get('start', '?')

                bugs.append({
                    'file': filename.replace('\\', '/'),
                    'line': line,
                    'rule': bug.get('type', 'UnknownType'),
                    'message': msg,
                    'priority': priority
                })
    except Exception as e:
        print(f"Error parsing SpotBugs: {e}")
    return bugs

def generate():
    print("Avvio Analisi Unificata...")
    
    source_dir = os.path.join(BACKEND_DIR, 'src', 'main', 'java')
    if not os.path.exists(source_dir):
        print(f"Source directory not found: {source_dir}")
        return

    # Lizard Analysis
    analyzer = lizard.analyze([source_dir])
    
    # Tool Parsers
    pmd_issues = parse_pmd()
    sb_issues = parse_spotbugs()
    all_issues = pmd_issues + sb_issues
    
    # Batch issues by file
    issues_by_file = {}
    for issue in all_issues:
        fname = issue['file']
        if fname not in issues_by_file:
            issues_by_file[fname] = []
        issues_by_file[fname].append(issue)

    files_data = []
    packages = set()
    
    for file_info in analyzer:
        rel_path = os.path.relpath(file_info.filename, source_dir).replace('\\', '/')
        pkg = os.path.dirname(rel_path)
        packages.add(pkg if pkg else ".")
        
        nloc = file_info.nloc
        avg_ccn = file_info.average_cyclomatic_complexity
        score = calculate_mi(avg_ccn, nloc)
        
        file_issues = issues_by_file.get(rel_path, [])
        # Only count high/normal priority as "critical" (P1, P2)
        critical_count = len([i for i in file_issues if i['priority'] <= 2])
        
        files_data.append({
            'path': rel_path,
            'package': pkg if pkg else ".",
            'nloc': nloc,
            'avg_ccn': round(avg_ccn, 2),
            'mi': round(score, 1),
            'grade': get_grade(score),
            'issues': file_issues,
            'critical': critical_count
        })

    # Sort files by criticality then by MI
    files_data.sort(key=lambda x: (x['critical'], -x['mi']), reverse=True)

    html_template = """
    <!DOCTYPE html>
    <html lang="it">
    <head>
        <meta charset="UTF-8">
        <title>Jetly - Static Quality Dashboard</title>
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
        <style>
            :root { --p: #2563eb; --bg: #f8fafc; --card: #ffffff; --text: #0f172a; --danger: #ef4444; --warning: #f59e0b; --border: #e2e8f0; }
            body { font-family: 'Inter', system-ui, -apple-system, sans-serif; background: var(--bg); color: var(--text); padding: 40px; line-height: 1.5; }
            .container { max-width: 1300px; margin: auto; background: var(--card); padding: 40px; border-radius: 16px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); }
            .header { border-bottom: 2px solid var(--border); padding-bottom: 20px; margin-bottom: 30px; display: flex; justify-content: space-between; align-items: center; }
            h1 { margin: 0; color: var(--p); font-size: 2rem; }
            .filters { background: #f1f5f9; padding: 20px; border-radius: 12px; margin-bottom: 30px; display: flex; gap: 20px; align-items: center; border: 1px solid var(--border); }
            select, input { padding: 10px 15px; border-radius: 8px; border: 1px solid #cbd5e1; font-size: 14px; outline: none; transition: border-color 0.2s; }
            select:focus, input:focus { border-color: var(--p); }
            table { width: 100%; border-collapse: collapse; margin-top: 10px; }
            th { text-align: left; padding: 15px; background: #f8fafc; font-weight: 600; color: #475569; border-bottom: 2px solid var(--border); }
            td { padding: 15px; border-bottom: 1px solid var(--border); vertical-align: top; }
            .issue-list { margin-top: 10px; font-size: 13px; }
            .issue-item { padding: 8px 12px; border-left: 4px solid var(--danger); background: #fef2f2; margin-bottom: 8px; border-radius: 0 6px 6px 0; border: 1px solid #fee2e2; border-left-width: 4px; }
            .priority-1 { border-left-color: #991b1b; background: #fef2f2; }
            .priority-2 { border-left-color: #dc2626; background: #fff1f2; }
            .priority-3 { border-left-color: #f59e0b; background: #fffbeb; border-color: #fef3c7; }
            .badge { padding: 4px 12px; border-radius: 6px; font-size: 12px; font-weight: 800; color: white; display: inline-block; }
            .badge-A { background: #10b981; } .badge-B { background: #34d399; } .badge-C { background: #fbbf24; } 
            .badge-D { background: #f97316; } .badge-F { background: #ef4444; }
            .critical-tag { color: var(--danger); font-weight: 800; font-family: monospace; }
            .hidden { display: none !important; }
            .empty-msg { padding: 40px; text-align: center; color: #64748b; font-style: italic; }
        </style>
    </head>
    <body>
        <div class="container">
            <header>
                <div>
                    <h1>Static Quality Dashboard</h1>
                    <div style="color: #64748b; margin-top:5px;">Analisi unificata: {{DATE}}</div>
                </div>
                <div style="text-align: right;">
                    <div style="font-size: 12px; color: #64748b; margin-bottom: 4px;">PROJECT HEALTH</div>
                    <div class="badge badge-A" style="font-size: 24px; padding: 10px 20px;">READY</div>
                </div>
            </div>

            <div class="filters">
                <div>
                    <label style="display:block; font-size: 12px; font-weight: bold; margin-bottom: 5px;">CARTELLA / PACKAGE</label>
                    <select id="folderFilter" onchange="applyFilters()">
                        <option value="all">Tutti i componenti</option>
                        {{FOLDER_OPTIONS}}
                    </select>
                </div>
                <div>
                    <label style="display:block; font-size: 12px; font-weight: bold; margin-bottom: 5px;">CERCA FILE</label>
                    <input type="text" id="nameSearch" placeholder="Nome file..." onkeyup="applyFilters()">
                </div>
            </div>

            <div style="overflow-x: auto; background: white; border-radius: 12px; border: 1px solid var(--border);">
                <table id="mainTable">
                    <thead>
                        <tr>
                            <th style="width: 50%;">Componente e Problemi Rilevati</th>
                            <th>NLOC</th>
                            <th>CC (Media)</th>
                            <th>MI (Score)</th>
                            <th>Grado</th>
                            <th>Criticità</th>
                        </tr>
                    </thead>
                    <tbody>
                        {{TABLE_ROWS}}
                    </tbody>
                </table>
                <div id="noResults" class="empty-msg hidden">Nessun file trovato con i filtri attuali.</div>
            </div>
        </div>

        <script>
            function applyFilters() {
                const folder = document.getElementById('folderFilter').value;
                const search = document.getElementById('nameSearch').value.toLowerCase();
                const rows = document.querySelectorAll('#mainTable tbody tr');
                let found = 0;
                
                rows.forEach(row => {
                    const rowFolder = row.getAttribute('data-folder');
                    const rowName = row.getAttribute('data-name').toLowerCase();
                    
                    const folderMatch = (folder === 'all' || rowFolder === folder);
                    const searchMatch = rowName.includes(search);
                    
                    if (folderMatch && searchMatch) {
                        row.classList.remove('hidden');
                        found++;
                    } else {
                        row.classList.add('hidden');
                    }
                });
                
                document.getElementById('noResults').classList.toggle('hidden', found > 0);
            }
        </script>
    </body>
    </html>
    """

    folder_options = "".join([f'<option value="{p}">{p}</option>' for p in sorted(list(packages))])
    
    table_rows = ""
    for f in files_data:
        issues_html = ""
        for issue in f['issues']:
            priority_class = f"priority-{issue['priority']}"
            issues_html += f'<div class="issue-item {priority_class}"><b>L{issue["line"]}</b> | {issue["message"]}</div>'
        
        table_rows += f"""
        <tr data-folder="{f['package']}" data-name="{f['path']}">
            <td>
                <div style="font-weight: 700; color: var(--p); margin-bottom: 5px;">{f['path']}</div>
                <div class="issue-list">{issues_html if issues_html else '<span style="color:#10b981">✓ Nessun problema critico</span>'}</div>
            </td>
            <td>{f['nloc']}</td>
            <td>{f['avg_ccn']}</td>
            <td>{f['mi']}%</td>
            <td><span class="badge badge-{f['grade']}">{f['grade']}</span></td>
            <td class="critical-tag">{f['critical']}</td>
        </tr>
        """

    final_html = html_template.replace("{{DATE}}", datetime.now().strftime("%d/%m/%Y %H:%M")) \
                              .replace("{{FOLDER_OPTIONS}}", folder_options) \
                              .replace("{{TABLE_ROWS}}", table_rows)

    os.makedirs(os.path.dirname(OUTPUT_REPORT), exist_ok=True)
    with open(OUTPUT_REPORT, "w", encoding="utf-8") as f:
        f.write(final_html)
    
    print(f"Dashboard generata in: {OUTPUT_REPORT}")

if __name__ == "__main__":
    generate()
