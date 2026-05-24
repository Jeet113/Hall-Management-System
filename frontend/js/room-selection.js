// Update room selection page functionalities
async function loadMyGroups() {
    try {
        showLoading('myGroups');
        const data = await StudentAPI.getMyGroups();
        
        // Combine created and member groups
        const allGroups = [...(data.createdGroups || []), ...(data.memberGroups || [])];
        
        if (allGroups.length === 0) {
            document.getElementById('myGroups').innerHTML = '<p>No groups yet</p>';
            return;
        }

        const groupsHtml = allGroups.map(group => `
            <div class="group-item">
                <h4>Group ${group.groupId}</h4>
                ${group.creator ? `<p>Creator: ${group.creator.name}</p>` : ''}
                <p>Members: ${group.members ? group.members.length : 0}/4</p>
                <p>Total Points: ${group.totalPoints || 0}</p>
                <p>Status: ${group.preferencesSubmittedAt ? 'Preferences Submitted' : 'Pending Preferences'}</p>
                ${group.members && group.members.length === 4 && !group.preferencesSubmittedAt ? 
                    `<button class="btn btn-sm btn-primary" onclick="showPreferencesModal(${group.groupId})">Submit Preferences</button>` : 
                    ''
                }
            </div>
        `).join('');
        
        document.getElementById('myGroups').innerHTML = groupsHtml;
    } catch (error) {
        console.error('Error loading groups:', error);
        document.getElementById('myGroups').innerHTML = '<p>Error loading groups</p>';
        handleApiError(error, 'Failed to load groups');
    }
}

async function loadAvailableGroups() {
    try {
        showLoading('availableGroups');
        const groups = await StudentAPI.getAllGroups();
        
        // Filter out full groups
        const availableGroups = groups.filter(group => group.members.length < 4);
        
        if (availableGroups.length === 0) {
            document.getElementById('availableGroups').innerHTML = '<p>No available groups</p>';
            return;
        }

        const groupsHtml = availableGroups.map(group => `
            <div class="group-item">
                <h4>Group ${group.groupId}</h4>
                ${group.creator ? `<p>Creator: ${group.creator.name}</p>` : ''}
                <p>Members: ${group.members ? group.members.length : 0}/4</p>
                <p>Total Points: ${group.totalPoints || 0}</p>
                <button class="btn btn-sm btn-primary" onclick="showJoinGroupModal(${group.groupId})">Join Group</button>
            </div>
        `).join('');
        
        document.getElementById('availableGroups').innerHTML = groupsHtml;
    } catch (error) {
        console.error('Error loading available groups:', error);
        document.getElementById('availableGroups').innerHTML = '<p>Error loading groups</p>';
        handleApiError(error, 'Failed to load available groups');
    }
}